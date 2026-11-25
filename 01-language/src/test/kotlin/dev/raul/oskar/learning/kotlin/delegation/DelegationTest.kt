package dev.raul.oskar.learning.kotlin.delegation

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.oop.AccountStatus
import java.math.BigDecimal
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DelegationTest {
    private fun entry(amount: String, memo: String = "m") = Entry("ACC-1", Money.of(amount), memo)

    @Test
    fun `class delegation forwards what is not overridden`() {
        val audit = mutableListOf<String>()
        val ledger = AuditedLedger(SimpleLedger(), audit)
        ledger.post(entry("100.00", "depósito"))
        assertEquals(Money.of("100.00"), ledger.balance("ACC-1"))   // balance lo generó `by inner`
        assertEquals(listOf("ACC-1 100.00 USD depósito"), audit)
    }

    @Test
    fun `calls inside the delegate do not see the override`() {
        val audit = mutableListOf<String>()
        val ledger = AuditedLedger(SimpleLedger(), audit)
        ledger.postAll(listOf(entry("10.00"), entry("20.00")))
        assertEquals(Money.of("30.00"), ledger.balance("ACC-1"))
        assertEquals(emptyList(), audit)                          // postAll -> inner.post: sin auditoría

        val fixedAudit = mutableListOf<String>()
        AuditedLedgerFixed(SimpleLedger(), fixedAudit).postAll(listOf(entry("10.00"), entry("20.00")))
        assertEquals(2, fixedAudit.size)
    }

    @Test
    fun `the delegate is fixed at construction`() {
        val first = SimpleLedger()
        val second = SimpleLedger()
        val ledger = SwitchableLedger(first)
        ledger.target = second
        ledger.post(entry("5.00"))
        assertEquals(Money.of("5.00"), first.balance("ACC-1"))     // sigue yendo al primero
        assertEquals(Money.zero(), second.balance("ACC-1"))
    }

    @Test
    fun `lazy computes once even with many threads`() {
        val cache = RateCache { Thread.sleep(50); mapOf("EUR" to BigDecimal("0.92")) }
        assertEquals(0, cache.loads)
        val start = CountDownLatch(1)
        val pool = Executors.newFixedThreadPool(8)
        val results = (1..8).map { pool.submit<Map<String, BigDecimal>> { start.await(); cache.rates } }
        start.countDown()
        results.forEach { assertEquals(BigDecimal("0.92"), it.get().getValue("EUR")) }
        pool.shutdown()
        assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS))
        assertEquals(1, cache.loads)                               // SYNCHRONIZED: un solo cálculo
        assertEquals(setOf("EUR"), cache.currencies)
    }

    @Test
    fun `a lazy initializer that throws is retried`() {
        var calls = 0
        val cache = RateCache { if (++calls == 1) error("servicio caído") else mapOf("EUR" to BigDecimal.ONE) }
        assertFailsWith<IllegalStateException> { cache.rates }
        assertEquals(mapOf("EUR" to BigDecimal.ONE), cache.rates)  // la excepción no quedó guardada
        assertEquals(2, cache.loads)
    }

    @Test
    fun `by map reads the key on every access and fails late`() {
        val source = mutableMapOf<String, Any?>("currency" to "USD", "perTransfer" to 50_000L, "daily" to 100L)
        val limits = AccountLimits(source)
        source["perTransfer"] = 1L
        assertEquals(1L, limits.perTransfer)                      // no copió el valor: lo busca cada vez
        source.remove("currency")
        assertFailsWith<NoSuchElementException> { limits.currency }   // "Key currency is missing in the map."
        source["perTransfer"] = "50000"
        assertFailsWith<ClassCastException> { limits.perTransfer }    // el tipo se comprueba al leer
        source["perTransfer"] = 5.9
        assertEquals(5L, limits.perTransfer)                      // pasa por Number.longValue(): trunca sin error
    }

    @Test
    fun `vetoable rejects a negative daily limit`() {
        val limits = AccountLimits(mapOf("currency" to "USD", "perTransfer" to 1L, "daily" to 100L))
        limits.daily = -5
        assertEquals(100L, limits.daily)
        limits.daily = 0
        assertEquals(0L, limits.daily)
    }

    @Test
    fun `observable keeps the status history in order`() {
        val account = Account("ACC-1")
        account.status = AccountStatus.FROZEN
        account.status = AccountStatus.FROZEN                     // sin cambio: no se anota
        account.status = AccountStatus.CLOSED
        assertEquals(listOf(AccountStatus.OPEN to AccountStatus.FROZEN, AccountStatus.FROZEN to AccountStatus.CLOSED), account.history)
        // Afuera, history es List: `account.history.add(...)` no compila ("unresolved reference 'add'", medido).
    }

    @Suppress("DEPRECATION")
    @Test
    fun `a property can delegate to another property`() {
        val account = Account("ACC-1")
        account.state = AccountStatus.FROZEN
        assertEquals(AccountStatus.FROZEN, account.status)
        assertEquals(1, account.history.size)                     // pasó por el observable de status
    }

    @Test
    fun `lateinit and notNull fail at runtime`() {
        val job = TransferJob()
        assertFalse(job.hasReference())
        assertFailsWith<UninitializedPropertyAccessException> { job.reference }
        assertFailsWith<IllegalStateException> { job.attempts }   // "Property attempts should be initialized before get."
        job.reference = "TX-1"
        job.attempts = 0
        assertTrue(job.hasReference())
        assertEquals(0, job.attempts)
    }

    @Test
    fun `a custom delegate receives the property name`() {
        val log = mutableListOf<String>()
        val draft = TransferDraft(log)
        draft.to = "ACC-2"
        draft.cents = 1_500
        draft.cents = 1_500
        assertEquals(listOf("to:  -> ACC-2", "cents: 0 -> 1500"), log)
    }

    @Test
    fun `provideDelegate validates when the object is built`() {
        val flags = FeatureFlags(mapOf("instantTransfers" to "true", "fxFallback" to "false"))
        assertTrue(flags.instantTransfers)
        assertFalse(flags.fxFallback)
        val missing = assertFailsWith<IllegalArgumentException> { FeatureFlags(mapOf("instantTransfers" to "true")) }
        assertEquals("falta la clave 'fxFallback'", missing.message)
        assertFailsWith<IllegalArgumentException> { FeatureFlags(mapOf("instantTransfers" to "yes", "fxFallback" to "false")) }
    }
}
