package dev.raul.oskar.learning.kotlin.reactive

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.kotlin.circuitbreaker.executeSuspendFunction
import kotlinx.coroutines.delay
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.data.redis.core.ReactiveStringRedisTemplate
import org.springframework.resilience.annotation.Retryable
import org.springframework.stereotype.Component
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.util.concurrent.atomic.AtomicInteger

/** El proveedor externo, `suspend`. */
interface FxProvider {
    suspend fun rate(from: String, to: String): BigDecimal
}

@Component
class FakeFxProvider(properties: BankProperties) : FxProvider {
    private val rates = mapOf(("USD" to "EUR") to BigDecimal("0.9200"), ("EUR" to "USD") to BigDecimal("1.0870"))
    private val failuresLeft = AtomicInteger(properties.fx.fakeFailures)
    val calls = AtomicInteger()

    fun failNext(times: Int) = failuresLeft.set(times)

    override suspend fun rate(from: String, to: String): BigDecimal {
        calls.incrementAndGet()
        delay(1)                                                  // un proveedor de verdad suspende
        if (failuresLeft.getAndUpdate { if (it > 0) it - 1 else 0 } > 0) throw FxUnavailable("el proveedor falso falló a propósito")
        return rates[from to to] ?: throw FxUnavailable("no hay tasa $from → $to")
    }
}

/** Reintentos a mano con espera que suspende (ver `RetryProbe` y su prueba para `@Retryable` sobre `suspend`). */
@Service
class RetryingFx(private val provider: FxProvider) {
    suspend fun rate(from: String, to: String): BigDecimal {
        var last: FxUnavailable? = null
        repeat(4) { attempt ->
            try {
                return provider.rate(from, to)
            } catch (e: FxUnavailable) {
                last = e
                delay(10L * (attempt + 1))
            }
        }
        throw last!!
    }
}

/** Un bean con `@Retryable` del núcleo sobre un `suspend`, solo para medir si Spring 7 lo reintenta. */
@Service
class RetryProbe {
    val calls = AtomicInteger()

    @Retryable(includes = [FxUnavailable::class], maxRetries = 3, delay = 5)
    suspend fun failTwice(): String {
        if (calls.incrementAndGet() <= 2) throw FxUnavailable("falla ${calls.get()}")
        return "ok después de ${calls.get()} intentos"
    }
}

/**
 * El circuit breaker con la extensión de corrutinas de Resilience4j (`executeSuspendFunction`): las anotaciones de
 * Resilience4j no entienden `suspend`. Y la caché distribuida en Valkey, con `ReactiveStringRedisTemplate` (Lettuce
 * reactivo) y TTL: se lee y escribe sin bloquear.
 */
@Service
class FxService(
    private val retrying: RetryingFx,
    breakers: CircuitBreakerRegistry,
    private val redis: ReactiveStringRedisTemplate,
    private val properties: BankProperties,
) {
    private val breaker = breakers.circuitBreaker("fx")

    suspend fun rate(from: String, to: String): FxDto {
        val key = "fx::$from-$to"
        redis.opsForValue().get(key).awaitFirstOrNull()?.let { return FxDto(from, to, BigDecimal(it)) }
        val rate = breaker.executeSuspendFunction { retrying.rate(from, to) }
        redis.opsForValue().set(key, rate.toPlainString(), properties.fx.cacheTtl).awaitSingle()
        return FxDto(from, to, rate)
    }
}
