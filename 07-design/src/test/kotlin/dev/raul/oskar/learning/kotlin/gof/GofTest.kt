package dev.raul.oskar.learning.kotlin.gof

import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Order
import dev.raul.oskar.learning.kotlin.cases.Side
import dev.raul.oskar.learning.kotlin.cases.Tick
import dev.raul.oskar.learning.kotlin.gof.java.AuditedLedgerJava
import dev.raul.oskar.learning.kotlin.gof.java.CommandsJava
import dev.raul.oskar.learning.kotlin.gof.java.CommissionsJava
import dev.raul.oskar.learning.kotlin.gof.java.FeeScheduleJava
import dev.raul.oskar.learning.kotlin.gof.java.OrderTicketJava
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** Cada patrón con versión Java y Kotlin corre la MISMA batería contra las dos (lo que el ⚡ pide para ocho patrones). */
class GofTest {

    companion object {
        private val small = Order(1, "NVDA", Side.BUY, Money.of("140.00"), 10)          // nocional 1 400.00
        private val big = Order(2, "MSFT", Side.SELL, Money.of("420.00"), 100)          // nocional 42 000.00
        private val threshold = Money.of("10000.00")

        @JvmStatic
        fun commissionRules(): List<Arguments> = listOf(
            Arguments.of("kotlin", flat, percentOf("0.5"), tiered(threshold, flat, percentOf("0.1"))),
            Arguments.of("java", CommissionsJava.Flat(), CommissionsJava.Percent("0.5"),
                CommissionsJava.Tiered(threshold, CommissionsJava.Flat(), CommissionsJava.Percent("0.1"))),
        )

        @JvmStatic
        fun ledgers(): List<Arguments> = listOf(
            Arguments.of("kotlin", { audit: MutableList<String> -> AuditedLedger(InMemoryLedger(), audit) }),
            Arguments.of("java", { audit: MutableList<String> -> AuditedLedgerJava(InMemoryLedger(), audit) }),
        )
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("commissionRules")
    fun `strategy - the same commissions from Java classes and Kotlin lambdas`(
        @Suppress("UNUSED_PARAMETER") flavor: String, flatRule: CommissionRule, percent: CommissionRule, tieredRule: CommissionRule,
    ) {
        assertEquals(Money.of("1.00"), flatRule.commission(big))
        assertEquals(Money.of("7.00"), percent.commission(small))
        assertEquals(Money.of("1.00"), tieredRule.commission(small))
        assertEquals(Money.of("42.00"), tieredRule.commission(big))
    }

    @Test
    fun `a lambda strategy loses its name and an enum keeps it`() {
        assertFalse("flat" in flat.toString().lowercase(), flat.toString())
        assertEquals("FLAT", NamedCommission.FLAT.toString())
        assertEquals(Money.of("7.00"), NamedCommission.HALF_PERCENT.commission(small))
    }

    @Test
    fun `visitor - a sealed when and a Java visitor build the same book`() {
        val amended = Money.of("140.50")
        val kotlinBook = listOf(OrderCommand.Place(small), OrderCommand.Place(big), OrderCommand.Amend(1, amended), OrderCommand.Cancel(2))
            .fold(emptyMap<Long, Order>()) { book, cmd -> book.apply(cmd) }
        val javaBook = listOf(CommandsJava.Place(small), CommandsJava.Place(big), CommandsJava.Amend(1, amended), CommandsJava.Cancel(2))
            .fold(emptyMap<Long, Order>()) { book, cmd -> cmd.accept(CommandsJava.Applier(book)) }
        assertEquals(mapOf(1L to small.copy(price = amended)), kotlinBook)
        assertEquals(kotlinBook, javaBook)
    }

    @Test
    fun `a second operation over the sealed hierarchy is just another when`() {
        assertEquals(
            listOf("PLACE 1 BUY 10 NVDA @ 140.00 USD", "CANCEL 2", "AMEND 1 @ 1.00 USD"),
            listOf(OrderCommand.Place(small), OrderCommand.Cancel(2), OrderCommand.Amend(1, Money.of("1.00"))).map { it.describe() },
        )
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ledgers")
    fun `decorator - audits posts and forwards everything else`(
        @Suppress("UNUSED_PARAMETER") flavor: String, make: (MutableList<String>) -> Ledger,
    ) {
        val audit = mutableListOf<String>()
        val ledger = make(audit)
        ledger.post("ACC-00001234-82", Money.of("100.00"))
        ledger.post("ACC-00001234-82", Money.of("-30.00"))
        assertEquals(Money.of("70.00"), ledger.balance("ACC-00001234-82"))
        assertEquals(setOf("ACC-00001234-82"), ledger.accounts())
        assertEquals(listOf("POST ACC-00001234-82 100.00 USD", "POST ACC-00001234-82 -30.00 USD"), audit)
    }

    @Test
    fun `builder - named parameters give the same ticket and the same validation`() {
        val java = OrderTicketJava.builder().symbol("NVDA").side(Side.BUY).quantity(10).build()
        val kotlin = OrderTicket(symbol = "NVDA", side = Side.BUY, quantity = 10)
        assertEquals(listOf(java.symbol(), java.side(), java.quantity(), java.limit(), java.timeInForce()),
            listOf(kotlin.symbol, kotlin.side, kotlin.quantity, kotlin.limit, kotlin.timeInForce))
        assertFailsWith<IllegalArgumentException> { OrderTicketJava.builder().symbol("NVDA").side(Side.BUY).build() }
        assertFailsWith<IllegalArgumentException> { OrderTicket(symbol = "NVDA", side = Side.BUY, quantity = 0) }
    }

    @Test
    fun `operator invoke makes a factory look like a constructor`() {
        // Parece `new Ticker("nvda")`, pero devuelve la instancia cacheada: un constructor nunca haría eso.
        assertSame(Ticker("nvda"), Ticker.of(" NVDA "))
        assertEquals("NVDA", Ticker("nvda").symbol)
    }

    @Test
    fun `an object singleton is global state and an injected dependency is not`() {
        val notional = Money.of("1000.00")
        val before = FeeSchedule.ratePercent
        try {
            FeeSchedule.ratePercent = BigDecimal("1")                    // la prueba tiene que tocar el estado global
            assertEquals(Money.of("10.00"), feeWithGlobalSchedule(notional))
        } finally {
            FeeSchedule.ratePercent = before
        }
        assertEquals(Money.of("2.00"), feeWith(notional) { BigDecimal("0.2") })   // sin tocar nada global
        assertSame(FeeScheduleJava.getInstance(), FeeScheduleJava.getInstance())
    }

    @Test
    fun `template method is a higher-order function`() {
        val log = mutableListOf<String>()
        assertEquals(3, audited("suma", log) { 1 + 2 })
        assertFailsWith<IllegalStateException> { audited("falla", log) { error("sin fondos") } }
        assertEquals(listOf("BEGIN suma", "OK suma", "BEGIN falla", "FAIL falla: sin fondos"), log)
    }

    @Test
    fun `observer - collecting a StateFlow subscribes and cancelling unsubscribes`() = runTest {
        val feed = PriceFeed()
        val alerts = async { feed.alertsAbove("NVDA", BigDecimal("150")).take(2).toList() }
        yield()
        for ((symbol, price) in listOf("NVDA" to "149.00", "AAPL" to "300.00", "NVDA" to "151.25", "NVDA" to "152.00")) {
            feed.publish(Tick(symbol, BigDecimal(price)))
            yield()
        }
        assertEquals(listOf("NVDA sobre 150: 151.25", "NVDA sobre 150: 152.00"), alerts.await())
        assertTrue(alerts.isCompleted)                                    // take(2) cancela la colección: ya no escucha
    }
}
