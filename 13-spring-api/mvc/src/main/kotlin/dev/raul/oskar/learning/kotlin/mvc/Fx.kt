package dev.raul.oskar.learning.kotlin.mvc

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.cache.annotation.Cacheable
import org.springframework.resilience.annotation.Retryable
import org.springframework.stereotype.Component
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.body
import java.io.Serializable
import java.math.BigDecimal
import java.util.concurrent.atomic.AtomicInteger

data class FxDto(val from: String, val to: String, val rate: BigDecimal) : Serializable

/** El proveedor externo de tipos de cambio. Hay dos, y la configuración elige cuál existe (beans condicionales). */
interface FxProvider {
    fun rate(from: String, to: String): BigDecimal
}

/**
 * El proveedor falso (por defecto, y en las pruebas): tasas inventadas en memoria y una cantidad configurable de
 * fallas iniciales, para ver los reintentos y el circuit breaker. Cuenta las llamadas.
 */
@Component
@ConditionalOnProperty(name = ["bank.fx.mode"], havingValue = "fake", matchIfMissing = true)
class FakeFxProvider(properties: BankProperties) : FxProvider {
    private val rates = mapOf(("USD" to "EUR") to BigDecimal("0.9200"), ("EUR" to "USD") to BigDecimal("1.0870"))
    private val failuresLeft = AtomicInteger(properties.fx.fakeFailures)
    val calls = AtomicInteger()

    fun failNext(times: Int) = failuresLeft.set(times)

    override fun rate(from: String, to: String): BigDecimal {
        calls.incrementAndGet()
        if (failuresLeft.getAndUpdate { if (it > 0) it - 1 else 0 } > 0) throw FxUnavailable("el proveedor falso falló a propósito")
        return rates[from to to] ?: throw FxUnavailable("no hay tasa $from → $to")
    }
}

/** El proveedor real (`bank.fx.mode: http`): un `RestClient` contra `bank.fx.base-url`. */
@Component
@ConditionalOnProperty(name = ["bank.fx.mode"], havingValue = "http")
class HttpFxProvider(properties: BankProperties, builder: RestClient.Builder) : FxProvider {
    private val client = builder.baseUrl(properties.fx.baseUrl).build()

    override fun rate(from: String, to: String): BigDecimal = try {
        client.get().uri("/fx/{from}/{to}", from, to).retrieve().body<FxDto>()!!.rate
    } catch (e: RestClientException) {
        throw FxUnavailable("el proveedor no respondió: ${e.message}")
    }
}

/** Capa 1: reintentos con `@Retryable` del núcleo de Spring 7. */
@Service
class RetryingFx(private val provider: FxProvider) {
    @Retryable(includes = [FxUnavailable::class], maxRetries = 3, delay = 10)
    fun rate(from: String, to: String): BigDecimal = provider.rate(from, to)
}

/** Capa 2: circuit breaker de Resilience4j alrededor de los reintentos; abierto, ni siquiera llama. */
@Service
class ResilientFx(private val retrying: RetryingFx) {
    @CircuitBreaker(name = "fx")
    fun rate(from: String, to: String): BigDecimal = retrying.rate(from, to)
}

/** Capa 3: caché distribuida en Valkey, compartida entre instancias de la API (solo se cachean las respuestas buenas). */
@Service
class FxService(private val resilient: ResilientFx) {
    @Cacheable(cacheNames = ["fx"], key = "#from + '-' + #to", cacheManager = REDIS_CACHE)
    fun rate(from: String, to: String): FxDto = FxDto(from, to, resilient.rate(from, to))
}
