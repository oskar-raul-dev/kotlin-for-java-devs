package dev.raul.oskar.learning.kotlin.language14

import java.math.BigDecimal

/**
 * La mini app de cotizaciones "escrita como en 2020" (Kotlin 1.4.32). Cada comentario dice cómo se escribe hoy en la
 * base (2.4) y la etiqueta medida con `scripts/version-probes.sh`.
 */

/** Hoy: `entries` `[1.9]`. En 1.4, `values()`, que crea un arreglo nuevo en cada llamada. */
enum class Exchange(val code: String) {
    NORTH("XNOR"), SOUTH("XSOU");

    companion object {
        fun byCode(code: String): Exchange? = values().firstOrNull { it.code == code }
    }
}

/**
 * Hoy: `@JvmInline value class Cents` `[1.5]`. En 1.4 existía `inline class`, con el aviso
 * "The feature "inline classes" is experimental" (medido en este track). La base 2.4 ya no lo acepta como antes.
 */
@Suppress("EXPERIMENTAL_FEATURE_WARNING")
inline class Cents(val value: Long) {
    operator fun plus(other: Cents): Cents = Cents(value + other.value)
    fun toUsd(): BigDecimal = BigDecimal.valueOf(value, 2)
}

/** Hoy se escribiría `sealed interface` `[1.5]`; en 1.4 solo había `sealed class`, y sus hijas en el mismo archivo. */
sealed class QuoteResult {
    data class Found(val ticker: String, val price: Cents) : QuoteResult()
    data class Invalid(val line: String, val reason: String) : QuoteResult()
    object Empty : QuoteResult() {                     // hoy: data object [1.9], con toString() "Empty"
        override fun toString(): String = "Empty"
    }
}

/**
 * Hoy devolvería `Result<Cents>` `[1.5]`; en 1.4, `'kotlin.Result' cannot be used as a return type` (medido). Por eso
 * el código de la época tiene su propia jerarquía sellada (o devuelve null, o lanza).
 */
fun parseQuote(line: String): QuoteResult {
    if (line.isBlank()) return QuoteResult.Empty
    val parts = line.split(';')
    if (parts.size != 2) return QuoteResult.Invalid(line, "se esperaban 2 campos")
    val ticker = normalizeTicker(parts[0])
    val price = parts[1].trim().toBigDecimalOrNull()
        ?: return QuoteResult.Invalid(line, "precio no numérico")
    return QuoteResult.Found(ticker, Cents(price.movePointRight(2).longValueExact()))
}

/** Hoy: `uppercase()` `[1.5]`. `toUpperCase()` se deprecó en 1.5 y es error desde 2.1 (medido). */
fun normalizeTicker(raw: String): String = raw.trim().toUpperCase()

/**
 * Hoy: `lowercase().replaceFirstChar { it.uppercase() }`. `toLowerCase()` es error desde 2.1; `capitalize()`, en cambio,
 * sigue siendo solo un aviso de deprecación en 2.4 (medido con `scripts/version-probes.sh capitalize`).
 */
fun displayName(raw: String): String = raw.trim().toLowerCase().capitalize()

/**
 * Hoy: `Char.code` `[1.5]`. En 1.4, `toInt()`: `code` (como `lowercase()`) ya existía, pero experimental, y sin
 * `@OptIn(ExperimentalStdlibApi::class)` es error (medido). `sumBy` avisa desde 1.5: hoy, `sumOf`.
 */
fun checksum(ticker: String): Int = ticker.sumBy { it.toInt() } % 97

/**
 * Hoy: `ticks.maxOf { … }` `[1.4]`/`max()` no nulo `[1.7]`. En 1.4 `max()` y `minBy` estaban **deprecados** (devolvían
 * `T?`) a favor de `maxOrNull()`/`minByOrNull()`, nuevos en 1.4 (medido: aviso "'max(): T?' is deprecated").
 */
fun bestAndWorst(quotes: List<QuoteResult.Found>): Pair<QuoteResult.Found, QuoteResult.Found>? {
    val best = quotes.maxByOrNull { it.price.value } ?: return null
    val worst = quotes.minByOrNull { it.price.value } ?: return null
    return best to worst
}

/**
 * `buildList` existía en 1.4, pero detrás de `@ExperimentalStdlibApi` (estable en `[1.6]`). Y `@OptIn` mismo pedía
 * `-Xopt-in=kotlin.RequiresOptIn` (ver build.gradle.kts): dos opt-ins para algo que hoy es una línea.
 */
@OptIn(ExperimentalStdlibApi::class)
fun quoteLines(quotes: List<QuoteResult.Found>): List<String> = buildList {
    add("TICKER;PRICE")
    for (q in quotes) add("${q.ticker};${q.price.toUsd().toPlainString()}")
}
