package dev.raul.oskar.learning.kotlin.interop

import dev.raul.oskar.learning.kotlin.exceptions.FxRateClient
import dev.raul.oskar.learning.kotlin.exceptions.FxUnavailable
import java.math.BigDecimal

/**
 * La trampa de los platform types: sin tipo declarado, `currencyName` devuelve `String!` y el `String!` sale de esta
 * función tal cual. Nadie comprueba nada hasta que alguien, lejos de aquí, llama a `.length` sobre un null.
 */
fun rawName(table: LegacyRateTable, code: String) = table.currencyName(code)

/**
 * Declarar `String` en el borde sí comprueba: Kotlin inserta un chequeo y el NPE salta AQUÍ, con el nombre de la
 * llamada ("currencyName(...) must not be null", medido). Mejor que lejos, pero sigue siendo un NPE.
 */
fun requiredName(table: LegacyRateTable, code: String): String = table.currencyName(code)

/** Lo correcto: declarar `String?` en el borde y que el compilador obligue a tratar el null. */
fun nameOrCode(table: LegacyRateTable, code: String): String = table.currencyName(code) ?: code

/**
 * Con JSpecify, `findRate` ya es `BigDecimal?` de verdad: `legacy.findRate(a, b).scale()` no compila ("only safe (?.)
 * or non-null asserted (!!.) calls are allowed", medido en 2.1 y 2.4; en 2.0 era solo un aviso).
 */
fun LegacyFxClient.rateOrOne(from: String, to: String): BigDecimal = findRate(from, to) ?: BigDecimal.ONE

/**
 * El adaptador al `FxRateClient` de `exceptions`. `fetchRate` lanza `IOException` (comprobada en Java); Kotlin no
 * obliga a atraparla, y la deja pasar: `TransferService` la atrapa y la traduce a `FxUnavailable`. Un `FxRateClient`
 * escrito en Java no podría lanzarla: `rate` no declara `throws`, y `javac` lo rechaza.
 */
fun LegacyFxClient.asFxRateClient(): FxRateClient = FxRateClient { from, to ->
    fetchRate(from.currencyCode, to.currencyCode)
}

/** La misma traducción hecha en el borde, para quien no use `TransferService`. */
fun LegacyFxClient.strict(): FxRateClient = FxRateClient { from, to ->
    try {
        fetchRate(from.currencyCode, to.currencyCode)
    } catch (e: java.io.IOException) {
        throw FxUnavailable(e)
    }
}
