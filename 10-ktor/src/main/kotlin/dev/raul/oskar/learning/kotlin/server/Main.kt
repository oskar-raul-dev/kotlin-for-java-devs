package dev.raul.oskar.learning.kotlin.server

import dev.raul.oskar.learning.kotlin.cases.tickFeed
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * `./gradlew -p 10-ktor run` → servidor en http://localhost:8081 (GET /quotes, GET /quotes/ACME, WS /prices).
 * Un feed sintético publica un tick por segundo por ticker (Ctrl+C para cortar).
 */
fun main() {
    val hub = PriceHub()
    val jwt = JwtSettings()
    println("Token de admin para POST /alerts: ${jwt.token("admin")}")
    embeddedServer(Netty, port = 8081) {
        marketModule(hub, jwt)
        launch {                                                 // vive lo que vive la aplicación
            for (tick in tickFeed(steps = 3600)) {
                hub.publish(tick)
                if (tick.ticker == "NUBE") delay(1_000)
            }
        }
    }.start(wait = true)
}
