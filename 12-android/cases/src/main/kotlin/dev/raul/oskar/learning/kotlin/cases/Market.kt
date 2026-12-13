package dev.raul.oskar.learning.kotlin.cases

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.random.Random

// El Mercado (docs/Casos.md, caso B): los cinco tickers con su precio de referencia y un feed de precios inventado.

data class Tick(val ticker: String, val price: BigDecimal, val seq: Long)

/** Vela de un ticker: apertura, máximo, mínimo y cierre. */
data class Candle(val ticker: String, val open: BigDecimal, val high: BigDecimal, val low: BigDecimal, val close: BigDecimal)

val referencePrices: Map<String, BigDecimal> = linkedMapOf(
    "AAPL" to BigDecimal("230.00"),
    "MSFT" to BigDecimal("420.00"),
    "NVDA" to BigDecimal("140.00"),
    "AMZN" to BigDecimal("190.00"),
    "GOOG" to BigDecimal("170.00"),
)

/** Paseo aleatorio con semilla fija: cada tick mueve un ticker al azar ±0,5 %. Frío: cada colector empieza de cero. */
fun priceFeed(seed: Long, count: Int, periodMillis: Long = 0): Flow<Tick> = flow {
    val random = Random(seed)
    val prices = referencePrices.toMutableMap()
    repeat(count) { i ->
        val ticker = prices.keys.elementAt(random.nextInt(prices.size))
        val step = BigDecimal(random.nextInt(-50, 51)).movePointLeft(4)
        val price = (prices.getValue(ticker) * (BigDecimal.ONE + step)).setScale(2, RoundingMode.HALF_EVEN)
        prices[ticker] = price
        if (periodMillis > 0) delay(periodMillis)
        emit(Tick(ticker, price, i.toLong()))
    }
}

fun candleOf(ticks: List<Tick>): Candle {
    require(ticks.isNotEmpty()) { "una vela necesita al menos un tick" }
    return Candle(ticks.first().ticker, ticks.first().price, ticks.maxOf { it.price }, ticks.minOf { it.price }, ticks.last().price)
}
