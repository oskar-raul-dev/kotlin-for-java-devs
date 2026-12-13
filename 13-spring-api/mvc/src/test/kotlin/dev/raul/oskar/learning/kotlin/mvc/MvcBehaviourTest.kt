package dev.raul.oskar.learning.kotlin.mvc

import io.github.resilience4j.circuitbreaker.CircuitBreaker
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import jakarta.persistence.EntityManagerFactory
import org.hibernate.SessionFactory
import org.junit.jupiter.api.condition.EnabledIf
import org.springframework.aop.support.AopUtils
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.cache.CacheManager
import org.springframework.cache.jcache.JCacheCacheManager
import org.springframework.context.annotation.Import
import org.springframework.data.redis.core.StringRedisTemplate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Lo que el contrato no ve por HTTP: aciertos de caché, la caché distribuida y el circuit breaker. */
@SpringBootTest(properties = ["spring.jpa.properties.hibernate.generate_statistics=true"])
@Import(Containers::class)
@EnabledIf("dev.raul.oskar.learning.kotlin.mvc.MvcContractTest#docker")
class MvcBehaviourTest {

    @Autowired lateinit var accounts: AccountQueries
    @Autowired lateinit var fx: FxService
    @Autowired lateinit var provider: FakeFxProvider
    @Autowired lateinit var breakers: CircuitBreakerRegistry
    @Autowired lateinit var local: CacheManager
    @Autowired lateinit var redis: StringRedisTemplate
    @Autowired lateinit var emf: EntityManagerFactory

    private val stats get() = emf.unwrap(SessionFactory::class.java).statistics

    @BeforeTest
    fun clean() {
        local.cacheNames.forEach { local.getCache(it)?.clear() }
        redis.connectionFactory!!.connection.use { it.serverCommands().flushAll() }
        breakers.circuitBreaker("fx").reset()
        provider.failNext(0)
        stats.clear()
    }

    @Test
    fun `the local cache is EhCache through JCache and serves the second read`() {
        assertTrue(local is JCacheCacheManager)
        accounts.find("ACC-00001234-82")
        accounts.find("ACC-00001234-82")
        assertEquals(1L, stats.prepareStatementCount)                   // la segunda lectura no fue a la base
    }

    @Test
    fun `fx rates are cached in Valkey and the provider is not called again`() {
        fx.rate("USD", "EUR")
        val callsAfterFirst = provider.calls.get()
        // Medido: sin esperar a la clave, la segunda llamada a veces no encontraba la escritura recién hecha (falló de
        // vez en cuando, nunca con una lectura en el medio). Una caché distribuida no promete leer al instante lo que se
        // acaba de escribir desde otra conexión; la prueba espera a ver la clave antes de comprobar el acierto.
        val deadline = System.nanoTime() + 2_000_000_000
        while (redis.hasKey("fx::USD-EUR") != true && System.nanoTime() < deadline) Thread.sleep(10)
        fx.rate("USD", "EUR")
        assertEquals(callsAfterFirst, provider.calls.get())
        assertEquals(setOf("fx::USD-EUR"), redis.keys("fx::*"))
    }

    @Test
    fun `retries absorb transient provider failures`() {
        provider.failNext(2)
        val before = provider.calls.get()
        assertEquals(java.math.BigDecimal("1.0870"), fx.rate("EUR", "USD").rate)
        assertEquals(3, provider.calls.get() - before)                  // dos fallas y un éxito
    }

    @Test
    fun `the circuit breaker opens after repeated failures and stops calling the provider`() {
        provider.failNext(1_000)
        repeat(4) { assertFailsWith<FxUnavailable> { fx.rate("USD", "EUR") } }
        assertEquals(CircuitBreaker.State.OPEN, breakers.circuitBreaker("fx").state)
        val calls = provider.calls.get()
        assertFailsWith<io.github.resilience4j.circuitbreaker.CallNotPermittedException> { fx.rate("USD", "EUR") }
        assertEquals(calls, provider.calls.get())                       // abierto: ni siquiera llamó
    }

    @Test
    fun `the services are proxies - caching, retries and the breaker work through them`() {
        assertTrue(AopUtils.isAopProxy(accounts))
        assertTrue(AopUtils.isAopProxy(fx))
    }
}
