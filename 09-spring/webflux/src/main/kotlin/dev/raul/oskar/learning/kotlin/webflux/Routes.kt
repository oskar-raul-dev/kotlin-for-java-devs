package dev.raul.oskar.learning.kotlin.webflux

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.bodyValueAndAwait
import org.springframework.web.reactive.function.server.buildAndAwait
import org.springframework.web.reactive.function.server.coRouter
import org.springframework.web.server.WebFilter
import java.math.BigDecimal

const val TRACE_KEY = "traceId"

data class FxRate(val from: String, val to: String, val rate: BigDecimal)

/**
 * El estilo funcional: `coRouter { }` es el DSL de rutas con handlers `suspend` (en Java, `RouterFunctions.route()` con
 * `Mono<ServerResponse>`). Aquí sirve tipos de cambio inventados, que el [FxClient] consume por HTTP.
 */
@Component
class FxHandler {
    private val rates = mapOf("USD" to "EUR" to BigDecimal("0.9200"), "EUR" to "USD" to BigDecimal("1.0870"))

    suspend fun rate(request: ServerRequest): ServerResponse {
        val from = request.pathVariable("from")
        val to = request.pathVariable("to")
        val rate = rates[from to to] ?: return ServerResponse.notFound().buildAndAwait()
        return ServerResponse.ok().bodyValueAndAwait(FxRate(from, to, rate))
    }
}

@Configuration
class RoutesConfig {
    @Bean
    fun fxRoutes(handler: FxHandler) = coRouter {
        GET("/fx/{from}/{to}", handler::rate)
    }

    /** Un filtro que pone un `traceId` en el contexto de Reactor (no en un `ThreadLocal`: no hay hilo fijo). */
    @Bean
    fun traceFilter() = WebFilter { exchange, chain ->
        val traceId = exchange.request.headers.getFirst("X-Trace-Id") ?: "sin-traza"
        chain.filter(exchange).contextWrite { it.put(TRACE_KEY, traceId) }
    }
}

/**
 * `WebClient` con corrutinas: `awaitBody<FxRate>()` en vez de `bodyToMono(FxRate::class.java).block()`. No bloquea:
 * suspende la corrutina mientras llega la respuesta.
 */
class FxClient(private val client: WebClient) {
    suspend fun rate(from: String, to: String): FxRate = client.get().uri("/fx/{from}/{to}", from, to).retrieve().awaitBody()
}
