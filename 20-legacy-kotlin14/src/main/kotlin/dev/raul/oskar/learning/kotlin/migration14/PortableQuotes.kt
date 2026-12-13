package dev.raul.oskar.learning.kotlin.migration14

import java.math.BigDecimal

/**
 * La mini app de `language14` reescrita en el **subconjunto portable**: compila sin errores ni avisos con cada `kotlinc`
 * de 1.4.31 a 2.4.21 (medido con `scripts/migration-hops.sh`). Es el primer paso de una migración por saltos chicos:
 * limpiar en la versión vieja lo que la nueva va a rechazar, sin cambiar el comportamiento. `Migration14Test` compara
 * cada función con su original de `language14`.
 *
 * Qué se evita y por qué (los avisos y errores son los que mide el script sobre `Quotes.kt`):
 * - `toUpperCase()`/`toLowerCase()`/`capitalize()`: avisan desde 1.5 y son error desde 2.1, y `uppercase()` no existe
 *   en 1.4 → `Character.toUpperCase` carácter por carácter (igual en Java 6 y en Java 21).
 * - `Char.toInt()`: avisa desde 1.5, y `code` no existe en 1.4 → `c - '\u0000'`, que da el código como `Int` en las dos.
 * - `sumBy`: avisa desde 1.5 → `sumOf`, que ya es estable en 1.4 (medido: `scripts/version-probes.sh sum-of`).
 * - `max()`/`maxBy()`: deprecados en 1.4 y con otro tipo de retorno en 1.7 → `maxByOrNull`, igual en todas.
 * - `inline class`: experimental en 1.4 y deprecado desde 1.5 ("Use 'value' instead") → un `data class`. Se pierde la
 *   optimización y se gana portabilidad: el paso a `value class` es del salto a 1.5.
 * - `buildList` con opt-in: el opt-in cambió de opción (`-Xopt-in` → `-opt-in`) → un `ArrayList`.
 */
data class PortableCents(val value: Long) {
    operator fun plus(other: PortableCents): PortableCents = PortableCents(value + other.value)
    fun toUsd(): BigDecimal = BigDecimal.valueOf(value, 2)
}

/**
 * Mayúsculas sin la API de `String` que cambió: `Character.toUpperCase` existe igual en Java 6 y en Java 21. Pero no
 * es equivalente: carácter por carácter, "ß" queda "ß", y `toUpperCase()` de `String` da "SS" (prueba
 * `per-character upper case differs …`). Para tickers ASCII da lo mismo; un reemplazo "portable" también se prueba.
 */
fun upper(text: String): String {
    val chars = CharArray(text.length)
    for (i in text.indices) chars[i] = Character.toUpperCase(text[i])
    return String(chars)
}

fun lower(text: String): String {
    val chars = CharArray(text.length)
    for (i in text.indices) chars[i] = Character.toLowerCase(text[i])
    return String(chars)
}

fun portableNormalizeTicker(raw: String): String = upper(raw.trim())

fun portableDisplayName(raw: String): String {
    val l = lower(raw.trim())
    return if (l.isEmpty()) l else upper(l.substring(0, 1)) + l.substring(1)
}

/** `c - '\u0000'` da el código del carácter como `Int` en 1.4 y en 2.4, sin `toInt()` ni `code`; `sumOf`, sin `sumBy`. */
fun portableChecksum(ticker: String): Int = ticker.sumOf { it - '\u0000' } % 97

fun portableBest(prices: Map<String, PortableCents>): String? = prices.entries.maxByOrNull { it.value.value }?.key

fun portableQuoteLines(prices: List<Pair<String, PortableCents>>): List<String> {
    val out = ArrayList<String>(prices.size + 1)
    out.add("TICKER;PRICE")
    for ((ticker, cents) in prices) out.add(ticker + ";" + cents.toUsd().toPlainString())
    return out
}
