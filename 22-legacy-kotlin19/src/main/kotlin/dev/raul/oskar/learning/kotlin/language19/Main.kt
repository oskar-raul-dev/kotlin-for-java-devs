package dev.raul.oskar.learning.kotlin.language19

import java.math.BigDecimal

fun main() {
    println("Kotlin ${KotlinVersion.CURRENT} (K1)")
    val events = listOf(
        MarketEvent.Trade(Ticker.ACME, BigDecimal("101.25"), 1_500),
        MarketEvent.Quote(Ticker.NUBE, BigDecimal("7.30"), BigDecimal("7.40")),
        MarketEvent.Halt,
    )
    events.forEach { println("  $it → ${describe(it)} · ticker=${tickerOf(it)} · valor=${tradeValue(it)}") }
    println("Tickers: ${Ticker.entries.joinToString()} · parse(' luma ') = ${Ticker.parse(" luma ")}")
    println("Menor de los 3 primeros: ${lowestOfFirst(Ticker.entries.map { it.reference }, 3)}")
    println(priceLabel(Ticker.ACME, BigDecimal("101.25")))
}
