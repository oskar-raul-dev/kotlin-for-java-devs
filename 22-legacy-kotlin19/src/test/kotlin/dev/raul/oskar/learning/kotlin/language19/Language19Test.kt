package dev.raul.oskar.learning.kotlin.language19

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class Language19Test {

    private val trade = MarketEvent.Trade(Ticker.ACME, BigDecimal("101.25"), 1_500)
    private val quote = MarketEvent.Quote(Ticker.NUBE, BigDecimal("7.30"), BigDecimal("7.40"))

    @Test
    fun `entries and data object are already there in 1_9`() {
        assertEquals(Ticker.LUMA, Ticker.parse(" luma "))
        assertEquals(5, Ticker.entries.size)
        assertEquals("Halt", MarketEvent.Halt.toString())
    }

    @Test
    fun `open range, non null min and definitely non null types`() {
        val prices = Ticker.entries.map { it.reference }
        assertEquals(BigDecimal("18.20"), lowestOfFirst(prices, 3))
        assertFailsWith<NoSuchElementException> { lowestOfFirst(emptyList(), 3) }     // min() no nulo lanza
        assertEquals(BigDecimal("7.35"), firstPresent(listOf(null, BigDecimal("7.35"), null)))
    }

    @Test
    fun `generic value class keeps its type parameter only at compile time`() {
        val a = Id<Ticker>("ACME")
        val b = Id<MarketEvent>("ACME")
        assertEquals(a.value, b.value)
    }

    @Test
    fun `without guards the condition lives inside the branch`() {
        assertEquals("bloque de ACME", describe(trade))
        assertEquals("trade de ACME", describe(trade.copy(quantity = 10)))
        assertEquals("mercado detenido", describe(MarketEvent.Halt))
    }

    @Test
    fun `K1 needs one branch per type and an explicit cast after a boolean val`() {
        assertEquals(Ticker.NUBE, tickerOf(quote))
        assertNull(tickerOf(MarketEvent.Halt))
        assertEquals(BigDecimal("151875.00"), tradeValue(trade))
        assertNull(tradeValue(quote))
    }

    @Test
    fun `a dollar sign in a template is written the long way before 2_2`() {
        assertEquals("ACME: \$101.25", priceLabel(Ticker.ACME, BigDecimal("101.25")))
    }
}
