package dev.raul.oskar.learning.kotlin.language14

/**
 * Lo que Kotlin 1.4 sí trajo (y por eso el código de la época ya lo usa): `fun interface`, coma final, mezclar
 * argumentos con nombre y posicionales, `ArrayDeque`, `runningFold`, `maxByOrNull`, la inferencia nueva.
 */

/** `fun interface` `[1.4]`: conversión SAM para interfaces de Kotlin (antes solo para las de Java). */
fun interface PriceRule {
    fun accepts(cents: Long): Boolean
}

val positive = PriceRule { it > 0 }

/** Coma final `[1.4]` en parámetros y argumentos. */
fun alert(
    ticker: String,
    threshold: Cents,
    above: Boolean = true,      // ← coma final permitida desde 1.4
): String = "$ticker ${if (above) ">" else "<"} ${threshold.toUsd()}"

/** `ArrayDeque` de Kotlin `[1.4]`: una ventana de los últimos N precios. */
class Window(private val size: Int) {
    private val values = ArrayDeque<Long>()

    fun push(cents: Long): Window {
        values.addLast(cents)
        if (values.size > size) values.removeFirst()
        return this
    }

    fun average(): Double = if (values.isEmpty()) 0.0 else values.average()
}

/** `runningFold` `[1.4]`: el acumulado de los cambios de precio. */
fun cumulative(changes: List<Long>): List<Long> = changes.runningFold(0L) { acc, x -> acc + x }
