package dev.raul.oskar.learning.kotlin.inline

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.exceptions.FxRateClient
import java.math.BigDecimal
import java.util.Currency
import java.util.concurrent.Executor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class InlineTest {
    private val alice = AccountId("ACC-00001234-82")
    private val bob = AccountId("ACC-00005678-39")
    private val usd = Currency.getInstance("USD")
    private val eur = Currency.getInstance("EUR")

    @Test
    fun `value classes validate in init`() {
        assertFailsWith<IllegalArgumentException> { AccountId("ACME") }
        assertEquals(Cents(1999), Cents.of(Money.of("19.99")))
        assertEquals(Money.of("19.99"), Cents(1999).toMoney())
        assertFailsWith<ArithmeticException> { Cents(Long.MAX_VALUE) + Cents(1) }   // exacta, sin desborde silencioso
    }

    @Test
    fun `value classes compile to their underlying type in signatures`() {
        val methods = InMemoryLedger::class.java.declaredMethods.filter { !it.isSynthetic }
        val credit = methods.single { it.name.startsWith("credit-") }   // nombre alterado: Java no lo llama
        assertEquals(listOf(String::class.java, Long::class.javaPrimitiveType), credit.parameterTypes.toList())
        val transfer = methods.single { it.name.startsWith("transfer-") }
        assertEquals(Long::class.javaPrimitiveType, transfer.returnType)
        // Un Cents? ya no cabe en un long: el parámetro es el objeto Cents.
        val ifPresent = methods.single { it.name.startsWith("creditIfPresent-") }
        assertEquals(Cents::class.java, ifPresent.parameterTypes[1])
    }

    @Test
    fun `a value class is boxed as Any, as nullable and inside collections`() {
        val asAny: Any = Cents(5)
        assertEquals<Class<*>>(Cents::class.java, asAny.javaClass)
        val inList: List<Any> = listOf(Cents(5))
        assertEquals<Class<*>>(Cents::class.java, inList.single().javaClass)
        assertEquals(Cents(5), asAny)                    // equals por valor, como un data class
    }

    @Test
    fun `the ledger moves cents and refuses an overdraft`() {
        val ledger = InMemoryLedger()
        ledger.open(alice, Cents(10_000))
        ledger.open(bob)
        assertEquals(Cents(7_500), ledger.transfer(alice, bob, Cents(2_500)))
        assertFailsWith<IllegalStateException> { ledger.transfer(bob, alice, Cents(2_501)) }
        assertEquals(mapOf(alice to Cents(7_500), bob to Cents(2_500)), ledger.snapshot())
        assertFalse(ledger.creditIfPresent(bob, null))
        assertTrue(ledger.creditIfPresent(bob, Cents(1)))
        assertEquals(Cents(2_501), ledger.balance(bob))
    }

    @Test
    fun `a non-local return leaves the calling function`() {
        val balances = mapOf(alice to Cents(10), bob to Cents(-5))
        assertEquals(bob, firstOverdrawn(balances))
        assertNull(firstOverdrawn(mapOf(alice to Cents(1))))
        assertEquals(listOf(bob), overdrawnAccounts(balances))
    }

    @Test
    fun `break and continue work inside inline lambdas`() {
        val amounts = listOf(Cents(40), Cents(0), Cents(50), Cents(30), Cents(5))
        assertEquals(Cents(90), postUntilLimit(amounts, Cents(100)))   // el 30 pasaría el límite: break
        assertEquals(Cents(0), postUntilLimit(emptyList(), Cents(100)))
    }

    @Test
    fun `measured runs the block once and lets a val be initialized`() {
        val total: Int
        var reports = 0
        measured({ reports++ }) { total = 42 }            // compila por el contrato callsInPlace(EXACTLY_ONCE)
        assertEquals(42, total)
        assertEquals(1, reports)
        assertFailsWith<IllegalStateException> { measured({ reports++ }) { error("falla") } }
        assertEquals(2, reports)                          // onElapsed corre igual (finally)
    }

    @Test
    fun `retrying retries and keeps the last cause`() {
        val retries = mutableListOf<Int>()
        val rate = retrying(3, onRetry = { attempt, _ -> retries += attempt }) { attempt ->
            if (attempt < 3) error("timeout $attempt") else BigDecimal("0.92")
        }
        assertEquals(BigDecimal("0.92"), rate)
        assertEquals(listOf(1, 2), retries)
        val failure = assertFailsWith<IllegalStateException> { retrying(2) { error("caído") } }
        assertEquals("falló después de 2 intentos", failure.message)
        assertEquals("caído", failure.cause?.message)
    }

    @Test
    fun `a return inside retrying leaves the enclosing function`() {
        fun firstAttemptThatWorks(): Int {
            retrying(5) { attempt -> if (attempt == 2) return attempt * 100 else error("no") }
        }
        assertEquals(200, firstAttemptThatWorks())
    }

    @Test
    fun `a crossinline fallback runs inside the new client`() {
        val calls = mutableListOf<String>()
        val flaky = FxRateClient { from, to -> if (to == eur) error("caído") else BigDecimal.ONE }
        val safe = flaky.withFallback { from, to -> calls += "$from→$to"; BigDecimal("0.90") }
        assertEquals(BigDecimal.ONE, safe.rate(usd, usd))
        assertEquals(BigDecimal("0.90"), safe.rate(usd, eur))
        assertEquals(listOf("USD→EUR"), calls)
    }

    @Test
    fun `a crossinline task on another thread escapes the caller's try`() {
        var escaped: Throwable? = null
        val otherThread = Executor { task ->
            val thread = Thread(task)
            thread.setUncaughtExceptionHandler { _, e -> escaped = e }
            thread.start()
            thread.join()
        }
        var caughtByCaller = false
        try {
            onExecutor(otherThread) { error("falla en el otro hilo") }
        } catch (e: IllegalStateException) {
            caughtByCaller = true
        }
        assertFalse(caughtByCaller)
        assertIs<IllegalStateException>(escaped)
    }

    @Test
    fun `a noinline lambda is stored and can be invoked later`() {
        val trail = mutableListOf<() -> String>()
        val result = audited(trail, { "transferencia de $alice" }) { 7 }
        assertEquals(7, result)
        assertEquals("transferencia de ACC-00001234-82", trail.single()())
        assertSame(trail.single(), trail.first())        // es un objeto de verdad
    }

    @Test
    fun `a contract gives a smart cast after requireBalanced`() {
        val postings: List<Posting>? = listOf(Posting(alice, Cents(500)), Posting(bob, Cents(-500)))
        requireBalanced(postings)
        assertEquals(2, postings.size)                    // sin ?. ni !!: smart cast por el contrato
        assertFailsWith<IllegalArgumentException> { requireBalanced(null) }
        assertFailsWith<IllegalArgumentException> { requireBalanced(listOf(Posting(alice, Cents(1)), Posting(bob, Cents(0)))) }
    }

    @Test
    fun `a false contract ends in an NPE`() {
        val missing: String? = null
        assertTrue(lyingIsPresent(missing))
        assertFailsWith<NullPointerException> {
            if (lyingIsPresent(missing)) missing.length else 0   // compila: el contrato "promete" no nulo
        }
    }
}
