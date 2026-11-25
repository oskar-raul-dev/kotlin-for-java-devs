package dev.raul.oskar.learning.kotlin.generics

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.io.readResource
import dev.raul.oskar.learning.kotlin.json.Halt
import dev.raul.oskar.learning.kotlin.json.MarketEvent
import dev.raul.oskar.learning.kotlin.json.Quote
import dev.raul.oskar.learning.kotlin.json.Tick
import dev.raul.oskar.learning.kotlin.json.Trade
import dev.raul.oskar.learning.kotlin.oop.LimitOrder
import dev.raul.oskar.learning.kotlin.oop.MarketOrder
import dev.raul.oskar.learning.kotlin.oop.Order
import dev.raul.oskar.learning.kotlin.oop.Side
import java.math.BigDecimal

fun main() {
    val trades = listOf(
        Trade("ACME", 1, BigDecimal("100.00"), 10),
        Trade("ORBX", 2, BigDecimal("42.50"), 25),
    )
    val events: List<MarketEvent> = trades + Quote("NUBE", 3, BigDecimal("7.32"), BigDecimal("7.34")) +
        Halt("ORBX", 4, "volatilidad")

    println("== Varianza ==")
    val recorder = TickerRecorder()                       // un Handler<MarketEvent>...
    println("trades pasados a un Handler<MarketEvent>: ${feedTrades(trades, recorder)} → ${recorder.tickers}")
    val source: Source<MarketEvent> = ListSource(trades)  // ...y un Source<Trade> como Source<MarketEvent>
    println("primer evento de la fuente: ${source.next()}")
    val sink = mutableListOf<Any>()
    println("copiados a un MutableList<Any>: ${copyEvents(trades, sink)}")
    println("proyección estrella: ${describeAll(listOf(trades[0], null, 42))}")

    println("\n== Borrado y reified ==")
    println("ArrayList<Trade> y ArrayList<String> son la misma clase: ${sameClassAtRuntime()}")
    println("con Class<T>: ${onlyOfClass(events, Quote::class.java)}")
    println("con reified:  ${events.only<Halt>()} (${typeName<Halt>()})")
    val ticks = decode<List<Tick>>(readResource("/data/ticks.json"))
    println("decode<List<Tick>>: ${ticks.size} ticks, el primero de ${ticks.first().ticker}")
    println("escribir en un Trade[] visto como Object[]: ${writeIntoTradeArray()}")

    println("\n== Cotas, T & Any, alias ==")
    println("highest(precios) = ${highest(listOf(Money.of("7.33"), Money.of("99.84")))}")
    println("highestSerializable(tickers) = ${highestSerializable(listOf("ACME", "ORBX", "NUBE"))}")
    println("firstPresent = ${firstPresent(listOf(null, "ORBX"))}")
    val mixed: Map<String, Any?> = mapOf("ACME" to Money.of("100"), "nota" to "sin precio", "ORBX" to Money.of("42.50"))
    println("valuesOfType<_, Money>() = ${mixed.valuesOfType<_, Money>()}")
    val prices: Prices = mapOf("ACME" to Money.of("100"), "ORBX" to Money.of("42.50"))
    println("portafolio = ${prices.valueOf(mapOf("ACME" to 10L, "ORBX" to 25L))}")
    println("un alias no protege: ${accountLabel("ACME")}")

    println("\n== Libro genérico ==")
    val limits = OrderBook<LimitOrder>()
        .add(LimitOrder("ORD-1", "ACME", Side.BUY, 10, Money.of("99.50")))
        .add(LimitOrder("ORD-2", "ACME", Side.BUY, 5, Money.of("99.80")))
    println("mejor compra: ${limits.bestBid()}, comprometido: ${limits.committed()}")
    val any = OrderBook<Order>().add(limits.orders(Side.BUY).first()).add(MarketOrder("ORD-3", "ACME", Side.SELL, 3))
    println("libro mixto: ${any.ladder()}, total de los dos: ${totalOrders(limits) + totalOrders(any)}")
}
