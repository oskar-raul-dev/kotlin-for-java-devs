package dev.raul.oskar.learning.kotlin.ktortesting

import dev.raul.oskar.learning.kotlin.cases.MarketMessage
import dev.raul.oskar.learning.kotlin.cases.Subscribe
import dev.raul.oskar.learning.kotlin.cases.tickFeed
import dev.raul.oskar.learning.kotlin.client.marketClient
import dev.raul.oskar.learning.kotlin.server.PriceHub
import dev.raul.oskar.learning.kotlin.server.marketModule
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.receiveDeserialized
import io.ktor.client.plugins.websocket.sendSerialized
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json

/**
 * Lo que las pruebas de la lección hacen en memoria (`testApplication`), aquí con un puerto de verdad (8083): un cliente
 * WebSocket que se suscribe a NUBE y recibe tres precios mientras el servidor publica el feed.
 */
fun main() = runBlocking {
    val hub = PriceHub()
    val server = embeddedServer(Netty, port = 8083) { marketModule(hub) }.start(wait = false)
    val http = marketClient(baseUrl = "http://localhost:8083") {
        install(WebSockets) { contentConverter = KotlinxWebsocketSerializationConverter(Json) }
    }
    val publisher = launch {
        delay(300)                                               // que el cliente se suscriba primero
        tickFeed(steps = 20).forEach { hub.publish(it); delay(10) }
    }
    http.webSocket("ws://localhost:8083/prices") {
        sendSerialized(Subscribe(setOf("NUBE")))
        repeat(3) { println("recibido: ${receiveDeserialized<MarketMessage>()}") }
    }
    publisher.cancel()
    http.close()
    server.stop(100, 1_000)
}
