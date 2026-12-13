package dev.raul.oskar.learning.kotlin.reactive

import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import io.github.resilience4j.circuitbreaker.CircuitBreaker
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.condition.EnabledIf
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.cache.CacheManager
import org.springframework.cache.caffeine.CaffeineCache
import org.springframework.context.annotation.Import
import org.springframework.data.redis.core.ReactiveStringRedisTemplate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@SpringBootTest
@Import(Containers::class)
@EnabledIf("dev.raul.oskar.learning.kotlin.reactive.ReactiveContractTest#docker")
class ReactiveBehaviourTest {

    @Autowired lateinit var accounts: AccountQueries
    @Autowired lateinit var fx: FxService
    @Autowired lateinit var provider: FakeFxProvider
    @Autowired lateinit var breakers: CircuitBreakerRegistry
    @Autowired lateinit var caches: CacheManager
    @Autowired lateinit var redis: ReactiveStringRedisTemplate
    @Autowired lateinit var probe: RetryProbe

    /** `nativeCache` es una vista síncrona; la caché asíncrona de Caffeine se pide con `asyncCache` (medido). */
    private val accountCache get() = (caches.getCache("accounts") as CaffeineCache).asyncCache

    @BeforeTest
    fun clean() = runBlocking {
        caches.cacheNames.forEach { caches.getCache(it)?.clear() }
        redis.connectionFactory.reactiveConnection.serverCommands().flushAll().awaitFirstOrNull()
        breakers.circuitBreaker("fx").reset()
        provider.failNext(0)
        Unit
    }

    @Test
    fun `Cacheable on a suspend function caches the value in async Caffeine`() = runBlocking {
        val first = accounts.find("ACC-00001234-82")
        val second = accounts.find("ACC-00001234-82")
        assertEquals(first, second)
        assertEquals(1L, accountCache.synchronous().stats().hitCount())
        assertEquals(first, accountCache.getIfPresent("ACC-00001234-82")?.get())   // el valor, no la corrutina
    }

    @Test
    fun `fx rates are cached in Valkey through the reactive template`() = runBlocking {
        fx.rate("USD", "EUR")
        val calls = provider.calls.get()
        fx.rate("USD", "EUR")
        assertEquals(calls, provider.calls.get())
        assertEquals("0.9200", redis.opsForValue().get("fx::USD-EUR").awaitFirstOrNull())
    }

    @Test
    fun `the circuit breaker wraps a suspend function and opens`() = runBlocking {
        provider.failNext(1_000)
        repeat(4) { assertFailsWith<FxUnavailable> { fx.rate("USD", "EUR") } }
        assertEquals(CircuitBreaker.State.OPEN, breakers.circuitBreaker("fx").state)
        val calls = provider.calls.get()
        assertFailsWith<CallNotPermittedException> { fx.rate("USD", "EUR") }
        assertEquals(calls, provider.calls.get())
    }

    @Test
    fun `the core Retryable on a suspend function`() = runBlocking {
        val result = runCatching { probe.failTwice() }
        println("Retryable sobre suspend: $result, llamadas = ${probe.calls.get()}")
        assertEquals(RETRYABLE_SUSPEND_CALLS, probe.calls.get())
    }

    companion object {
        // Medido en Spring 7.1: el interceptor de @Retryable entiende Mono/Flux, pero no una función suspend: una sola
        // llamada y la excepción sale sin reintentos. Por eso RetryingFx y TransferFacade reintentan a mano.
        const val RETRYABLE_SUSPEND_CALLS = 1
    }
}
