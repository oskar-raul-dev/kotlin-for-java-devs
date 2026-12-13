package dev.raul.oskar.learning.kotlin.server

import dev.raul.oskar.learning.kotlin.cases.AlertRule
import dev.raul.oskar.learning.kotlin.cases.ApiError
import dev.raul.oskar.learning.kotlin.cases.MarketMessage
import dev.raul.oskar.learning.kotlin.cases.Quote
import dev.raul.oskar.learning.kotlin.cases.Subscribe
import dev.raul.oskar.learning.kotlin.cases.Tick
import dev.raul.oskar.learning.kotlin.cases.tickFeed
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.receiveDeserialized
import io.ktor.client.plugins.websocket.sendSerialized
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** El servidor en memoria con `testApplication`: sin puertos, el cliente de la prueba habla directo con el módulo. */
class ServerTest {

    private val jwt = JwtSettings()

    private fun ApplicationTestBuilder.market(hub: PriceHub = PriceHub().apply { tickFeed(steps = 2).forEach(::publish) }): PriceHub {
        application { marketModule(hub, jwt) }
        return hub
    }

    private fun ApplicationTestBuilder.jsonClient() = createClient {
        install(ContentNegotiation) { json() }
        install(WebSockets) { contentConverter = KotlinxWebsocketSerializationConverter(Json) }
    }

    @Test
    fun `quotes come from the hub as JSON`() = testApplication {
        val hub = market()
        val quote = jsonClient().get("/quotes/acme").body<Quote>()
        assertEquals(hub.quote("ACME"), quote)
        assertEquals(5, jsonClient().get("/quotes").body<List<Quote>>().size)
    }

    @Test
    fun `StatusPages turns an unknown ticker into a 404 with a useful body`() = testApplication {
        market()
        val response = jsonClient().get("/quotes/XXXX")
        assertEquals(HttpStatusCode.NotFound, response.status)
        assertEquals(ApiError("unknown-ticker", "ticker desconocido: XXXX"), response.body<ApiError>())
    }

    @Test
    fun `alerts need an admin JWT`() = testApplication {
        val hub = market()
        val rule = AlertRule("ACME", "100.00", true)
        val noToken = jsonClient().post("/alerts") { contentType(ContentType.Application.Json); setBody(rule) }
        assertEquals(HttpStatusCode.Unauthorized, noToken.status)
        val viewer = jsonClient().post("/alerts") { bearerAuth(jwt.token("viewer")); contentType(ContentType.Application.Json); setBody(rule) }
        assertEquals(HttpStatusCode.Unauthorized, viewer.status)
        val admin = jsonClient().post("/alerts") { bearerAuth(jwt.token("admin")); contentType(ContentType.Application.Json); setBody(rule) }
        assertEquals(HttpStatusCode.Created, admin.status)
        assertEquals(listOf(rule), hub.rules())
    }

    @Test
    fun `a bad alert is a 400 through StatusPages`() = testApplication {
        market()
        val response = jsonClient().post("/alerts") {
            bearerAuth(jwt.token("admin")); contentType(ContentType.Application.Json); setBody(AlertRule("XXXX", "1.00", true))
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue("ticker desconocido" in response.bodyAsText())
    }

    @Test
    fun `a WebSocket subscriber receives only its tickers`() = testApplication {
        val hub = market(PriceHub())
        jsonClient().webSocket("/prices") {
            sendSerialized(Subscribe(setOf("NUBE")))
            // Publicar después de suscribir: el SharedFlow no tiene replay.
            val publisher = launch {
                kotlinx.coroutines.delay(100)
                tickFeed(steps = 3).forEach(hub::publish)
            }
            val received = List(3) { receiveDeserialized<MarketMessage>() }
            publisher.join()
            assertEquals(listOf("NUBE", "NUBE", "NUBE"), received.map { (it as MarketMessage.Price).tick.ticker })
        }
    }

    @Test
    fun `an alert fires when the price crosses its threshold`() = runBlocking {
        val hub = PriceHub()
        hub.addRule(AlertRule("ACME", "100.00", above = true))
        val messages = mutableListOf<MarketMessage>()
        val job = launch { hub.feedFor(setOf("ACME")).collect { messages += it } }
        while (hub.subscribers.value == 0) yield()               // esperar a que el colector se suscriba
        hub.publish(Tick("ACME", 0, "99.50"))
        hub.publish(Tick("ACME", 1, "100.50"))                  // cruza hacia arriba
        hub.publish(Tick("ACME", 2, "101.00"))                  // sigue arriba: sin alerta nueva
        delay(100)
        job.cancel()
        assertEquals(1, messages.count { it is MarketMessage.Alert })
        assertEquals(3, messages.count { it is MarketMessage.Price })
    }
}
