package dev.raul.oskar.learning.kotlin.livecoding

import dev.raul.oskar.learning.kotlin.cases.LedgerMovement
import dev.raul.oskar.learning.kotlin.cases.StatementLine
import dev.raul.oskar.learning.kotlin.cases.Tick
import dev.raul.oskar.learning.kotlin.cases.money
import java.math.BigDecimal
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LivecodingTest {
    private val t0 = LocalDateTime.of(2026, 10, 7, 9, 30)
    private fun ticks(vararg prices: String, symbol: String = "NVDA", qty: Int = 10) =
        prices.mapIndexed { i, p -> Tick(symbol, t0.plusMinutes(i.toLong()), money(p), qty) }

    // --- Problema 1: ventanas de precios ---

    @Test
    fun `widest range on the worked example`() {
        val feed = ticks("140.10", "141.00", "139.50", "142.20", "141.80", "138.90")
        assertEquals(money("3.30"), widestRange(feed, 3))                 // [142.20, 141.80, 138.90]
        assertEquals(widestRangeNaive(feed, 3), widestRange(feed, 3))
    }

    @Test
    fun `edge cases - empty, k larger than the list, k equal to one, ties`() {
        assertNull(widestRange(emptyList(), 2))
        assertNull(widestRange(ticks("10.00"), 2))
        assertEquals(money("0.00"), widestRange(ticks("10.00", "12.00"), 1))
        assertEquals(money("0.00"), widestRange(ticks("10.00", "10.00", "10.00"), 2))
        assertFailsWith<IllegalArgumentException> { widestRange(ticks("10.00"), 0) }
    }

    @Test
    fun `the fast version agrees with the naive one on random feeds`() {
        val random = Random(7)
        repeat(200) {
            val feed = List(random.nextInt(0, 40)) { i -> Tick("X", t0.plusMinutes(i.toLong()), BigDecimal(random.nextInt(9000, 11000)).movePointLeft(2), 1) }
            val k = random.nextInt(1, 10)
            assertEquals(widestRangeNaive(feed, k), widestRange(feed, k), "k=$k feed=${feed.map { it.price }}")
        }
    }

    // --- Problema 2: top por volumen ---

    @Test
    fun `top movers by volume with alphabetical ties - heap equals sort`() {
        val feed = ticks("1.00", "1.00", symbol = "NVDA", qty = 300) + ticks("1.00", symbol = "AAPL", qty = 600) +
            ticks("1.00", symbol = "MSFT", qty = 100)
        val expected = listOf(Volume("AAPL", 600), Volume("NVDA", 600))
        assertEquals(expected, topMoversSorted(feed, 2))
        assertEquals(expected, topMoversHeap(feed, 2))
        assertEquals(emptyList(), topMoversHeap(feed, 0))
        assertEquals(3, topMoversHeap(feed, 10).size)                   // k mayor que los tickers: todos
    }

    @Test
    fun `volume summed in Int overflows silently and Long does not`() {
        val big = ticks("1.00", "1.00", qty = Int.MAX_VALUE)
        assertTrue(volumeAsInt(big) < 0, "Int desborda a negativo sin error")
        assertEquals(2L * Int.MAX_VALUE, volumes(big).single().total)
    }

    // --- Problema 3: conciliación ---

    private val day = LocalDate.of(2026, 10, 7)

    @Test
    fun `reconciliation pairs each line with one movement - repeated amounts are a multiset`() {
        val statement = listOf(
            StatementLine(day, money("25.00"), "A"), StatementLine(day, money("25.00"), "B"),
            StatementLine(day, money("10.00"), "C"),
        )
        val ledger = listOf(
            LedgerMovement("ACC-1", day, money("25.00"), "k-1"),
            LedgerMovement("ACC-1", day, money("10.00"), "k-2"),
            LedgerMovement("ACC-1", day.plusDays(1), money("10.00"), "k-3"),
        )
        val r = reconcile(statement, ledger)
        assertEquals(2, r.matched)
        assertEquals(listOf("B"), r.onlyInStatement.map { it.text })
        assertEquals(listOf("k-3"), r.onlyInLedger.map { it.reference })
    }

    @Test
    fun `amounts with different scale are the same amount`() {
        val r = reconcile(listOf(StatementLine(day, BigDecimal("10.0"), "A")), listOf(LedgerMovement("ACC-1", day, money("10.00"), "k-1")))
        assertTrue(r.balanced)
        assertTrue(reconcile(emptyList(), emptyList()).balanced)
    }

    // --- Lo que se nota en vivo ---

    @Test
    fun `requireNotNull explains the failure and !! does not`() {
        val accounts = mapOf("ACC-1" to money("10.00"))
        val bang = assertFailsWith<NullPointerException> { accounts["ACC-2"]!! }
        val explained = assertFailsWith<IllegalArgumentException> { requireNotNull(accounts["ACC-2"]) { "no existe la cuenta ACC-2" } }
        assertEquals(null, bang.message)                                // !! no dice qué faltaba
        assertEquals("no existe la cuenta ACC-2", explained.message)
    }

    @Test
    fun `the rubric scores an attempt and penalizes running over time`() {
        val all = rubric.map { it.name }.toSet()
        assertEquals(10, score(Attempt("P1", Duration.ofMinutes(30), all)))
        assertEquals(8, score(Attempt("P1", Duration.ofMinutes(40), all)))
        assertEquals(0, score(Attempt("P1", Duration.ofMinutes(40), setOf(rubric.last().name))))
        assertFailsWith<IllegalArgumentException> { score(Attempt("P1", Duration.ofMinutes(1), setOf("magia"))) }
    }
}
