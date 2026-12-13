package dev.raul.oskar.learning.kotlin.kmp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/** commonTest corre en CADA target: jvm, iosSimulatorArm64, js y wasmJs (y Android en una prueba de dispositivo). */
class KmpTest {

    @Test
    fun `cents are exact and round half-even like the base Money`() {
        assertEquals("123.45", Cents(12_345).toString())
        assertEquals("-0.05", Cents(-5).toString())
        assertEquals(Cents(1_234), Cents.parse("12.34"))
        assertEquals(Cents(1_230), Cents.parse("12.3"))
        assertFailsWith<IllegalArgumentException> { Cents.parse("12.345") }
        assertEquals(Cents(50), Cents(100_000).basisPoints(5))
        assertEquals(Cents(2), Cents(250).basisPoints(100))          // 2.5 centavos → 2 (par)
        assertEquals(Cents(4), Cents(350).basisPoints(100))          // 3.5 centavos → 4 (par)
    }

    @Test
    fun `account ids carry an IBAN-like control`() {
        assertEquals("ACC-00001234-82", AccountId.of(1234).value)
        assertEquals("ACC-00005678-39", AccountId.of(5678).value)
        assertNotNull(AccountId.parse("ACC-00001234-82"))
        assertNull(AccountId.parse("ACC-00001234-83"))
        assertNull(AccountId.parse("ACC-1234-82"))
    }

    @Test
    fun `the order book matches by price then time without TreeMap`() {
        val book = OrderBook()
        book.submit(LimitOrder(1, Side.SELL, Cents(10_010), 50))
        book.submit(LimitOrder(2, Side.SELL, Cents(10_005), 30))
        book.submit(LimitOrder(3, Side.SELL, Cents(10_005), 10))
        val executions = book.submit(LimitOrder(4, Side.BUY, Cents(10_010), 60))
        assertEquals(listOf(Execution(4, 2, Cents(10_005), 30), Execution(4, 3, Cents(10_005), 10), Execution(4, 1, Cents(10_010), 20)), executions)
        assertEquals(Cents(10_010), book.bestAsk())
        assertNull(book.bestBid())
        book.submit(LimitOrder(5, Side.BUY, Cents(9_990), 5))
        assertTrue(book.bestBid()!! < book.bestAsk()!!)              // nunca queda cruzado
    }

    @Test
    fun `kotlin time Instant replaces java time in common code`() {
        val tick = Tick("ACME", Instant.parse("2026-10-26T14:30:00Z"), Cents(10_012), 300)
        assertEquals(1_793_025_000_000L, tick.at.toEpochMilliseconds())
        assertFailsWith<IllegalArgumentException> { Tick("ACME", tick.at, Cents(0), 1) }
    }

    @Test
    fun `portfolio rows value positions with the last price`() {
        val rows = portfolioRows(
            listOf(Position("NUBE", 100, Cents(800)), Position("ACME", 10, Cents(9_500))),
            mapOf("ACME" to Cents(10_012), "NUBE" to Cents(735)),
        )
        assertEquals(listOf("ACME", "NUBE"), rows.map { it.symbol })
        assertEquals(Cents(5_120), rows[0].pnl)
        assertEquals(Cents(-6_500), rows[1].pnl)
    }

    @Test
    fun `an injected time source beats expect class`() {
        val fixed = TimeSource { Instant.parse("2026-11-02T15:00:00Z") }
        assertEquals("2026-11-02T15:00:00Z", fixed.now().toString())
        assertTrue(systemTime.now() > fixed.now())
    }

    @Test
    fun `the same test sees a platform difference - Double to String`() {
        // Medido: la JVM, Android, iOS y Wasm escriben 1.0; JS escribe 1 (usa el número de JavaScript).
        val expected = if (platformName() == "JS") "1" else "1.0"
        assertEquals(expected, describe(1.0))
        assertEquals("1.5", describe(1.5))
    }

    @Test
    fun `every platform provides its actual`() {
        assertTrue(platformName() in setOf("JVM", "Android", "iOS", "JS", "Wasm"))
        assertTrue(NumberStyle().decimalSeparator in setOf('.', ','))
    }
}
