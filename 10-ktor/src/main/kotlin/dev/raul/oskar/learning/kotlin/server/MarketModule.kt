package dev.raul.oskar.learning.kotlin.server

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import dev.raul.oskar.learning.kotlin.cases.AlertRule
import dev.raul.oskar.learning.kotlin.cases.ApiError
import dev.raul.oskar.learning.kotlin.cases.MarketMessage
import dev.raul.oskar.learning.kotlin.cases.Subscribe
import dev.raul.oskar.learning.kotlin.cases.TICKERS
import dev.raul.oskar.learning.kotlin.cases.money
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSockets
import io.ktor.server.websocket.receiveDeserialized
import io.ktor.server.websocket.sendSerialized
import io.ktor.server.websocket.webSocket
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.onEach
import kotlinx.serialization.json.Json

/** Ticker que el servidor no conoce: `StatusPages` lo convierte en 404 con un cuerpo `ApiError`. */
class UnknownTicker(val ticker: String) : RuntimeException("ticker desconocido: $ticker")

/** La configuración de los JWT (inventada: en producción, el secreto viene del entorno). */
data class JwtSettings(val secret: String = "solo-para-el-curso", val issuer: String = "bank-market", val realm: String = "market")

/** El emisor de tokens para pruebas y para el `Main`: un JWT firmado con HMAC y un rol. */
fun JwtSettings.token(role: String): String =
    JWT.create().withIssuer(issuer).withClaim("role", role).sign(Algorithm.HMAC256(secret))

/**
 * El servidor de precios como un **módulo** de Ktor: una función de extensión de `Application` que instala plugins y
 * declara rutas. Todo es código: nada se descubre por anotaciones ni por el classpath. El orden importa: los plugins se
 * instalan antes de las rutas que los usan.
 */
fun Application.marketModule(hub: PriceHub, jwt: JwtSettings = JwtSettings()) {
    install(ContentNegotiation) { json(Json { encodeDefaults = true }) }

    install(StatusPages) {
        exception<UnknownTicker> { call, e -> call.respond(HttpStatusCode.NotFound, ApiError("unknown-ticker", e.message ?: "")) }
        exception<IllegalArgumentException> { call, e -> call.respond(HttpStatusCode.BadRequest, ApiError("bad-request", e.message ?: "")) }
    }

    install(Authentication) {
        jwt("admin") {
            realm = jwt.realm
            verifier(JWT.require(Algorithm.HMAC256(jwt.secret)).withIssuer(jwt.issuer).build())
            validate { credential -> if (credential.payload.getClaim("role").asString() == "admin") JWTPrincipal(credential.payload) else null }
        }
    }

    install(WebSockets) {
        contentConverter = KotlinxWebsocketSerializationConverter(Json)
    }

    routing {
        get("/quotes") {
            call.respond(TICKERS.mapNotNull { hub.quote(it) })
        }

        get("/quotes/{ticker}") {
            val ticker = call.parameters["ticker"]!!.uppercase()
            if (ticker !in TICKERS) throw UnknownTicker(ticker)
            call.respond(hub.quote(ticker) ?: throw UnknownTicker(ticker))
        }

        // Rutas protegidas por bloque: sin token válido con rol admin, 401.
        authenticate("admin") {
            post("/alerts") {
                val rule = call.receive<AlertRule>()            // receive se puede llamar una sola vez por petición
                require(rule.ticker in TICKERS) { "ticker desconocido: ${rule.ticker}" }
                money(rule.threshold)                            // valida el formato (NumberFormatException → 500 sin StatusPages)
                hub.addRule(rule)
                call.respond(HttpStatusCode.Created, rule)
            }
        }

        // Una sesión de WebSocket es una corrutina: el primer mensaje dice los tickers, después el servidor empuja.
        // El envío va en una corrutina hija y la sesión se queda leyendo `incoming`: así se entera de que el cliente
        // cerró y cancela el envío. La versión ingenua (solo el collect) dejaba el colector suscrito después del cierre,
        // porque nadie leía `incoming` (medido en la prueba `a WebSocket session is closed …`).
        webSocket("/prices") {
            val subscription = receiveDeserialized<Subscribe>()
            val sender = launch {
                hub.feedFor(subscription.tickers.map { it.uppercase() }.toSet())
                    .onEach { message -> sendSerialized<MarketMessage>(message) }
                    .collect()
            }
            try {
                incoming.consumeEach { }                         // el cliente no manda más; termina al cerrar
            } finally {
                sender.cancel()
            }
        }
    }
}
