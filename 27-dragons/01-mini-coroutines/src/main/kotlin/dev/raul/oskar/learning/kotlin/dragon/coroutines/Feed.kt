package dev.raul.oskar.learning.kotlin.dragon.coroutines

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.random.Random

// El caso: el feed del Mercado (docs/Casos.md, caso B). Esto ya está hecho (copia mínima de 02-coroutines/cases, decisión
// 22): los ticks con semilla y la referencia de velas con colecciones. Lo tuyo es candlesWithMini.

data class Tick(val ticker: String, val atMillis: Long, val price: BigDecimal)

data class Candle(val ticker: String, val startMillis: Long, val open: BigDecimal, val high: BigDecimal, val low: BigDecimal, val close: BigDecimal)

val TICKERS = listOf("ACME", "ORBX", "LUMA", "KAPA", "NUBE")

private val REFERENCE = mapOf("ACME" to "182.40", "ORBX" to "64.15", "LUMA" to "23.80", "KAPA" to "410.00", "NUBE" to "97.35")

/** Paseo aleatorio con semilla: `steps` pasos de `stepMillis`, un tick por ticker y paso. Datos inventados. */
fun tickFeed(seed: Long = 42, steps: Int = 120, stepMillis: Long = 1_000): List<Tick> {
    val random = Random(seed)
    val prices = REFERENCE.mapValues { BigDecimal(it.value) }.toMutableMap()
    return buildList {
        for (step in 0 until steps) for (ticker in TICKERS) {
            val p = prices.getValue(ticker)
            val next = (p + p * BigDecimal(random.nextInt(-50, 51)).movePointLeft(4)).setScale(2, RoundingMode.HALF_EVEN)
            prices[ticker] = next
            add(Tick(ticker, step * stepMillis, next))
        }
    }
}

/** La referencia: velas por ticker y ventana de [windowMillis], con colecciones y sin corrutinas. */
fun candlesReference(ticks: List<Tick>, windowMillis: Long): List<Candle> =
    ticks.groupBy { it.ticker to it.atMillis / windowMillis * windowMillis }
        .map { (key, list) ->
            Candle(key.first, key.second, list.first().price, list.maxOf { it.price }, list.minOf { it.price }, list.last().price)
        }
        .sortedWith(compareBy({ it.startMillis }, { it.ticker }))

/**
 * El pipeline del feed sobre la mini librería: una corrutina productora manda los ticks por un `MiniChannel` (con
 * `delay` entre pasos, reloj virtual), y el consumidor arma las velas con un `MiniFlow` sobre el canal. Debe dar
 * exactamente `candlesReference`.
 */
fun candlesWithMini(ticks: List<Tick>, windowMillis: Long): List<Candle> = TODO("🐉 1: el feed sobre la mini librería")
