package dev.raul.oskar.learning.kotlin.ktortesting

import dev.raul.oskar.learning.kotlin.cases.MarketMessage
import dev.raul.oskar.learning.kotlin.cases.Quote
import dev.raul.oskar.learning.kotlin.cases.Subscribe
import dev.raul.oskar.learning.kotlin.cases.tickFeed
import dev.raul.oskar.learning.kotlin.client.QuoteClient
import dev.raul.oskar.learning.kotlin.client.marketClient
import dev.raul.oskar.learning.kotlin.server.PriceHub
import dev.raul.oskar.learning.kotlin.server.marketModule
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.receiveDeserialized
import io.ktor.client.plugins.websocket.sendSerialized
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.serialization.JsonConvertException
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.server.testing.testApplication
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * El servidor de `server` y el cliente de `client` probados **juntos** en `testApplication`: el cliente real (con sus
 * plugins) usa el motor en memoria de la prueba (`client.engine`), sin red ni puertos. El modelo `@Serializable` de
 * `cases` es el contrato que comparten.
 */
class ContractTest {

    private fun hub() = PriceHub().apply { tickFeed(steps = 2).forEach(::publish) }

    @Test
    fun `the real client talks to the real module in memory`() = testApplication {
        val hub = hub()
        application { marketModule(hub) }
        marketClient(client.engine, baseUrl = "http://localhost").use { http ->
            val quotes = QuoteClient(http)
            assertEquals(hub.quote("KAPA"), quotes.quote("KAPA"))
            assertEquals(5, quotes.quotes().size)
            assertFailsWith<ClientRequestException> { quotes.quote("XXXX") }
        }
    }

    @Test
    fun `a test client without ContentNegotiation gets the JSON as text`() = testApplication {
        application { marketModule(hub()) }
        val text = client.get("/quotes/ACME").bodyAsText()       // el client por defecto de la prueba no sabe JSON
        assertTrue(text.startsWith("{\"ticker\":\"ACME\""), text)
    }

    /** El mismo dato con un campo renombrado (`last` en vez de `price`): así se ve un contrato roto. */
    @Serializable
    data class RenamedQuote(val ticker: String, val last: String, val seq: Int)

    @Test
    fun `a renamed field breaks the contract and fails on the client side`() = testApplication {
        application { marketModule(hub()) }
        marketClient(client.engine, baseUrl = "http://localhost").use { http ->
            assertEquals("ACME", http.get("/quotes/ACME").body<Quote>().ticker)
            // Ktor envuelve el error de kotlinx-serialization en su JsonConvertException ("unknown key 'price'").
            val error = assertFailsWith<JsonConvertException> { http.get("/quotes/ACME").body<RenamedQuote>() }
            assertTrue(error.cause is SerializationException && "price" in error.message!!, error.message)
        }
    }

    @Test
    fun `a WebSocket session is closed by the test and the server collector ends`() = testApplication {
        val hub = PriceHub()
        application { marketModule(hub) }
        val ws = createClient { install(WebSockets) { contentConverter = KotlinxWebsocketSerializationConverter(Json) } }
        ws.webSocket("/prices") {
            sendSerialized(Subscribe(setOf("ACME")))
            launch { delay(100); tickFeed(steps = 2).forEach(hub::publish) }
            assertTrue(receiveDeserialized<MarketMessage>() is MarketMessage.Price)
        }                                                        // al salir del bloque, la sesión se cierra
        delay(200)
        assertEquals(0, hub.subscribers.value, "no quedan colectores vivos en el servidor")
    }
}
