package dev.raul.oskar.learning.kotlin.client

import dev.raul.oskar.learning.kotlin.cases.tickFeed
import dev.raul.oskar.learning.kotlin.server.PriceHub
import dev.raul.oskar.learning.kotlin.server.marketModule
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import kotlinx.coroutines.runBlocking

/** El cliente contra un servidor levantado aquí mismo (puerto 8082), para no depender de otro proceso. */
fun main() = runBlocking {
    val hub = PriceHub().apply { tickFeed(steps = 3).forEach(::publish) }
    val server = embeddedServer(Netty, port = 8082) { marketModule(hub) }.start(wait = false)
    marketClient(baseUrl = "http://localhost:8082").use { http ->
        val quotes = QuoteClient(http)
        println("ACME: ${quotes.quote("ACME")}")
        println("Todas: ${quotes.quotes().joinToString { "${it.ticker}=${it.price}" }}")
        println("Desconocido: ${runCatching { quotes.quote("XXXX") }.exceptionOrNull()?.javaClass?.simpleName}")
    }
    server.stop(100, 1_000)
}
