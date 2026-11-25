package dev.raul.oskar.learning.kotlin.generics

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.io.readResource
import dev.raul.oskar.learning.kotlin.json.Halt
import dev.raul.oskar.learning.kotlin.json.MarketEvent
import dev.raul.oskar.learning.kotlin.json.Quote
import dev.raul.oskar.learning.kotlin.json.Tick
import dev.raul.oskar.learning.kotlin.json.Trade
import dev.raul.oskar.learning.kotlin.json.loadTicks
import dev.raul.oskar.learning.kotlin.oop.LimitOrder
import dev.raul.oskar.learning.kotlin.oop.MarketOrder
import dev.raul.oskar.learning.kotlin.oop.Order
import dev.raul.oskar.learning.kotlin.oop.Side
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GenericsTest {
    private val acme = Trade("ACME", 1, BigDecimal("100.00"), 10)
    private val orbx = Trade("ORBX", 2, BigDecimal("42.50"), 25)
    private val quote = Quote("NUBE", 3, BigDecimal("7.32"), BigDecimal("7.34"))
    private val halt = Halt("ORBX", 4, "volatilidad")
    private val events: List<MarketEvent> = listOf(acme, quote, orbx, halt)

    @Test
    fun `a Source of trades is a Source of events`() {
        // out T: la asignación compila sin cast ni comodín. Con `interface Source<T>` (invariante) no compilaría.
        val source: Source<MarketEvent> = ListSource(listOf(acme, orbx))
        assertEquals(acme, source.next())
        assertEquals(orbx, source.next())
        assertNull(source.next())
    }

    @Test
    fun `a Handler of events handles trades`() {
        // in T: un Handler<MarketEvent> se pasa donde se pide un Handler<Trade>.
        val recorder = TickerRecorder()
        assertEquals(2, feedTrades(listOf(acme, orbx), recorder))
        assertEquals(listOf("ACME", "ORBX"), recorder.tickers)
        // drain infiere T = Trade: Source<Trade> tal cual y Handler<MarketEvent> como Handler<Trade>.
        assertEquals(1, drain(ListSource(listOf(acme)), recorder))
    }

    @Test
    fun `use-site projections copy from out to in`() {
        val sink = mutableListOf<Any>("ya estaba")
        assertEquals(2, copyEvents(listOf(acme, orbx), sink))   // List<Trade> como out, MutableList<Any> como in
        assertEquals(listOf("ya estaba", acme, orbx), sink)
    }

    @Test
    fun `star projection reads as Any and still removes`() {
        assertEquals(listOf("Trade(ACME)", "null", "42"), describeAll(listOf(acme, null, 42)))
        val trades: MutableList<Trade> = mutableListOf(acme, orbx)
        assertEquals(1, dropFirst(trades))
        assertEquals(listOf(orbx), trades)
        // `(trades as MutableList<*>).add(acme)` no compila: la proyección estrella prohíbe escribir.
    }

    @Test
    fun `generic types are erased at runtime`() {
        assertTrue(sameClassAtRuntime())
        // `events is List<Trade>` no compila ("cannot check for instance of erased type"); solo `is List<*>`.
        assertEquals(listOf(quote), onlyOfClass(events, Quote::class.java))
    }

    @Test
    fun `reified filters by type without a Class parameter`() {
        assertEquals(listOf(acme, orbx), events.only<Trade>())
        assertEquals(listOf(halt), events.only<Halt>())
        assertEquals("Quote", typeName<Quote>())
    }

    @Test
    fun `reified decode keeps the type argument`() {
        val text = readResource("/data/ticks.json")
        val ticks = decode<List<Tick>>(text)
        assertEquals(loadTicks(text), ticks)
        assertEquals("NUBE", ticks.first().ticker)
    }

    @Test
    fun `jvm arrays are covariant and check every write`() {
        // Array<Trade> no se asigna a Array<MarketEvent> (no compila); con el cast, la JVM lanza al escribir.
        assertIs<ArrayStoreException>(writeIntoTradeArray())
    }

    @Test
    fun `bounds and where clauses`() {
        assertEquals(Money.of("99.84"), highest(listOf(Money.of("7.33"), Money.of("99.84"))))
        assertNull(highest(emptyList<Money>()))
        assertEquals("ORBX", highestSerializable(listOf("ACME", "ORBX", "NUBE")))
        assertEquals(BigDecimal("2"), highestSerializable(listOf(BigDecimal.ONE, BigDecimal("2"))))
        // highestSerializable(listOf(Money.of("1"))) no compila: Money es Comparable pero no Serializable.
    }

    @Test
    fun `T and Any excludes null in one use`() {
        val nullable: List<String?> = listOf(null, "ORBX", null)
        val first: String = firstPresent(nullable)        // String, no String?: no hace falta !!
        assertEquals("ORBX", first)
        assertFailsWith<NoSuchElementException> { firstPresent(listOf<String?>(null)) }
    }

    @Test
    fun `underscore infers the key type`() {
        val mixed: Map<String, Any?> = mapOf("ACME" to Money.of("100"), "nota" to "texto", "ORBX" to null)
        assertEquals(mapOf("ACME" to Money.of("100")), mixed.valuesOfType<_, Money>())
    }

    @Test
    fun `a typealias is only a name`() {
        val prices: Prices = mapOf("ACME" to Money.of("100"), "ORBX" to Money.of("42.50"))
        val plain: Map<String, Money> = prices             // mismo tipo: se asigna en los dos sentidos
        assertEquals(Money.of("2062.50"), plain.valueOf(mapOf("ACME" to 10L, "ORBX" to 25L)))
        assertFailsWith<NoSuchElementException> { prices.valueOf(mapOf("NUBE" to 1L)) }
        assertEquals("cuenta ACME", accountLabel("ACME")) // un ticker pasa como número de cuenta: no protege
    }

    @Test
    fun `generic order book keeps the concrete type`() {
        val limits = OrderBook<LimitOrder>()
            .add(LimitOrder("ORD-1", "ACME", Side.BUY, 10, Money.of("99.50")))
            .add(LimitOrder("ORD-2", "ACME", Side.BUY, 5, Money.of("99.80")))
            .add(LimitOrder("ORD-3", "ACME", Side.SELL, 4, Money.of("100.20")))
        val best: LimitOrder = limits.orders(Side.BUY).first()        // LimitOrder, sin cast
        assertEquals("ORD-1", best.id)
        assertEquals(Money.of("99.80"), limits.bestBid())
        assertEquals(Money.of("1894.80"), limits.committed())
        val ladder: OrderBook.Ladder = limits.ladder()
        assertEquals(mapOf(Side.BUY to 2, Side.SELL to 1), ladder)
        assertEquals(listOf("ORD-1", "ORD-2", "ORD-3"), limits.map { it.id })

        val mixed = OrderBook<Order>().add(best).add(MarketOrder("ORD-4", "ACME", Side.SELL, 3))
        assertEquals(Money.of("995.00"), mixed.committed())          // la orden a mercado no suma
        assertEquals(5, totalOrders(limits) + totalOrders(mixed))
        // `val any: OrderBook<Order> = limits` no compila: el libro es invariante (lee y escribe).
        // `mixed.bestBid()` tampoco: la extensión es solo para OrderBook<LimitOrder>.
        assertNotNull(mixed.orders(Side.SELL).single())
    }
}
