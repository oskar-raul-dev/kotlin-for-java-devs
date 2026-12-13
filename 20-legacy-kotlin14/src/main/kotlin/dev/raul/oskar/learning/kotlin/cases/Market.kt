package dev.raul.oskar.learning.kotlin.cases

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Copia mínima del Mercado (docs/Casos.md, caso B) para el track 1.4, escrita con lo que había en Kotlin 1.4: sin
 * `data object`, sin `entries` (se usa `values()`) y sin `buildList` estable. Tickers y precios inventados, los mismos
 * cinco de `01-language/datagen`.
 *
 * El track no depende de ninguna otra sección (decisión 22), y además compila con otro compilador: no podría.
 */
val TICKERS: List<String> = listOf("ACME", "ORBX", "LUMA", "KAPA", "NUBE")

/** Precio de referencia de cada ticker, en dólares con dos decimales. */
val REFERENCE_PRICES: Map<String, BigDecimal> = mapOf(
    "ACME" to BigDecimal("100.00"),
    "ORBX" to BigDecimal("42.50"),
    "LUMA" to BigDecimal("18.20"),
    "KAPA" to BigDecimal("250.00"),
    "NUBE" to BigDecimal("7.35"),
)

/** Un precio observado (milisegundos desde el inicio de la sesión). Precio en dólares, escala 2. */
data class Tick(val ticker: String, val atMillis: Long, val price: BigDecimal)

/** Redondeo del caso: escala 2, HALF_EVEN (el mismo del `Money` de la base). */
fun usd(text: String): BigDecimal = BigDecimal(text).setScale(2, RoundingMode.HALF_EVEN)

/**
 * Feed sintético con semilla (el mismo algoritmo que `02-coroutines/cases/Feed.kt`): caminata de ±0.5 % por paso.
 * Escrito como en 1.4: un `ArrayList` explícito, porque `buildList` todavía pedía `@ExperimentalStdlibApi`.
 */
fun tickFeed(seed: Long = 42, steps: Int = 10, stepMillis: Long = 1_000): List<Tick> {
    val random = java.util.Random(seed)
    val prices = HashMap(REFERENCE_PRICES)
    val out = ArrayList<Tick>(steps * TICKERS.size)
    for (step in 0 until steps) {
        for (ticker in TICKERS) {
            val change = BigDecimal.valueOf(random.nextInt(101) - 50L, 4)
            val next = (prices.getValue(ticker) * (BigDecimal.ONE + change)).setScale(2, RoundingMode.HALF_EVEN)
            prices[ticker] = next
            out.add(Tick(ticker, step * stepMillis, next))
        }
    }
    return out
}
