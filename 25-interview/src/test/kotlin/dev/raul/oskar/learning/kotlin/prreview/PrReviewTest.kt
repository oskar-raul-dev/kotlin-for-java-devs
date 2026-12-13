package dev.raul.oskar.learning.kotlin.prreview

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.math.BigDecimal
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PrReviewTest {

    // --- El material ---

    @Test
    fun `every PR in the index loads with a title, files and added lines`() {
        val prs = allPullRequests()
        assertEquals(6, prs.size)
        prs.forEach { pr ->
            assertTrue(pr.title.startsWith("PR "), pr.title)
            assertTrue(pr.files.isNotEmpty() && pr.files.all { it.endsWith(".kt") }, "${pr.name}: ${pr.files}")
            assertTrue(pr.added.isNotEmpty(), pr.name)
        }
    }

    @Test
    fun `each PR carries the problem it was seeded with`() {
        val seeded = mapOf(
            "pr01-runcatching-poller" to "runCatching {",
            "pr02-bang-chain" to "!!.mainAccountId!!",
            "pr03-lateinit-service" to "lateinit var lastError",
            "pr04-nested-scopes" to "list.run {",
            "pr05-mutable-key" to "var lastBalance",
            "pr06-entity-data-class" to "data class AccountEntity",
        )
        assertEquals(pullRequestNames().toSet(), seeded.keys)
        seeded.forEach { (name, fragment) -> assertTrue(loadPullRequest(name).adds(fragment), "$name no tiene `$fragment`") }
    }

    @Test
    fun `the review comments of PR 01 are anchored to its code and blockers come first`() {
        val pr01 = loadPullRequest("pr01-runcatching-poller")
        pr01Review.forEach { assertTrue(pr01.adds(it.anchor), "ancla sin código: ${it.anchor}") }
        assertEquals(Severity.BLOCKER, pr01Review.first().severity)
        assertEquals(pr01Review.sortedBy { it.severity }, pr01Review)
        assertTrue(pr01Review.all { it.risk.isNotBlank() && it.request.isNotBlank() })   // cada pedido dice por qué
    }

    // --- PR 01: la prueba que falla con el error y pasa con la corrección ---

    private class CountingClient(private val suspendForever: Boolean = false) : FxClient {
        val calls = AtomicInteger()
        val firstCall = CompletableDeferred<Unit>()
        override suspend fun rate(currency: String): BigDecimal {
            calls.incrementAndGet()
            firstCall.complete(Unit)
            if (suspendForever) delay(Long.MAX_VALUE)
            return BigDecimal("1.0850")
        }
    }

    /** Lanza un sondeo largo, lo cancela después de la primera llamada y devuelve cuántas llamadas se hicieron. */
    private fun callsAfterCancel(make: (FxClient) -> Poller): Int = runBlocking {
        val client = CountingClient()
        val job = launch(Dispatchers.Default) { make(client).poll("EUR", times = 1_000) { } }
        withTimeout(5_000) {
            client.firstCall.await()
            job.cancelAndJoin()
        }
        client.calls.get()
    }

    @Test
    fun `cancelling the poller stops it - the fix passes`() {
        assertTrue(callsAfterCancel { RatePoller(it, intervalMillis = 50) } <= 2)
    }

    @Test
    fun `the code as submitted keeps calling after cancellation - the seeded bug`() {
        // runCatching se traga cada CancellationException de delay: el bucle hace las 1000 llamadas sin pausa.
        assertEquals(1_000, callsAfterCancel { RatePollerAsSubmitted(it, intervalMillis = 50) })
    }

    @Test
    fun `latestOrNull in a cancelled coroutine - submitted returns null and goes on, fixed stops`() = runBlocking {
        suspend fun goesOnAfterCancel(make: (FxClient) -> Poller): Boolean {
            val client = CountingClient(suspendForever = true)
            var continued = false
            val job = launch(Dispatchers.Default) {
                make(client).latestOrNull("EUR")
                continued = true                                   // código que no debería correr si nos cancelaron
            }
            withTimeout(5_000) { client.firstCall.await(); job.cancelAndJoin() }
            return continued
        }
        assertTrue(goesOnAfterCancel { RatePollerAsSubmitted(it, 10) })
        assertFalse(goesOnAfterCancel { RatePoller(it, 10) })
    }

    @Test
    fun `the fixed poller survives a failing provider and keeps the pause`() = runBlocking {
        val calls = AtomicInteger()
        val flaky = FxClient { if (calls.incrementAndGet() % 2 == 0) throw FxUnavailable("sin respuesta") else BigDecimal("1.0850") }
        val rates = mutableListOf<BigDecimal>()
        val started = System.nanoTime()
        RatePoller(flaky, intervalMillis = 20).poll("EUR", times = 4) { rates += it }
        assertEquals(2, rates.size)
        assertTrue(System.nanoTime() - started >= 4 * 20_000_000L, "esperó también después de las fallas")
    }

    // --- Las otras trampas del temario ---

    @Test
    fun `a data class with var disappears from a HashSet when a field changes`() {
        val ref = MutableAccountRef("ACC-1", "USD", BigDecimal("10.00"))
        val notified = hashSetOf(ref)
        ref.lastBalance = BigDecimal("20.00")                          // cambia el hashCode
        assertFalse(ref in notified)                                     // "desapareció"
        assertEquals(1, notified.size)                                   // pero sigue ocupando lugar
        val keys = hashSetOf(AccountKey("ACC-1"))
        assertTrue(AccountKey("ACC-1") in keys)
    }

    @Test
    fun `lateinit that may never be set fails at runtime far from the cause`() {
        val config = LateinitFeeConfig().apply { configure(feesEnabled = false) }
        assertFailsWith<UninitializedPropertyAccessException> { config.feePolicy }
        assertEquals("sin comisión", config.describe())
        assertEquals("sin comisión", FeeConfig(null).describe())
        assertEquals("comisión estándar", FeeConfig("estándar").describe())
    }

    @Test
    fun `runCatchingCancellable rethrows cancellation and wraps the rest`() {
        assertFailsWith<kotlin.coroutines.cancellation.CancellationException> {
            runCatchingCancellable { throw kotlin.coroutines.cancellation.CancellationException("cancelado") }
        }
        assertTrue(runCatchingCancellable { throw FxUnavailable("x") }.isFailure)
        assertEquals(1, runCatchingCancellable { 1 }.getOrThrow())
    }
}
