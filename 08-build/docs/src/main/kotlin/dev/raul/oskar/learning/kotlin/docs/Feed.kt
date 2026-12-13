package dev.raul.oskar.learning.kotlin.docs

import java.math.BigDecimal
import java.time.LocalDate

/** Un tick del Mercado: el precio de un ticker en un día. */
data class Tick(val symbol: String, val day: LocalDate, val price: BigDecimal)

/** Una vela diaria: apertura, máximo, mínimo y cierre. */
data class Candle(
    val day: LocalDate,
    val open: BigDecimal,
    val high: BigDecimal,
    val low: BigDecimal,
    val close: BigDecimal,
)

/**
 * Las velas diarias de un ticker, en orden de día.
 *
 * Los ticks deben venir en orden de llegada: la apertura es el primero del día y el cierre el último.
 *
 * @param symbol el ticker (`NVDA`, `AAPL`…); los ticks de otros se ignoran.
 * @sample dev.raul.oskar.learning.kotlin.docs.samples.FeedSamples.dailyCandles
 */
fun candles(ticks: List<Tick>, symbol: String): List<Candle> = ticks
    .filter { it.symbol == symbol }
    .groupBy { it.day }
    .toSortedMap()
    .map { (day, list) ->
        val prices = list.map { it.price }
        Candle(day, prices.first(), prices.max(), prices.min(), prices.last())
    }
