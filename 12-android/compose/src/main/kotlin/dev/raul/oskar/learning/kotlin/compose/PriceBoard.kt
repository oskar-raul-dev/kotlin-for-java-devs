package dev.raul.oskar.learning.kotlin.compose

import dev.raul.oskar.learning.kotlin.cases.Tick
import java.math.BigDecimal

/** Hacia dónde se movió el precio de un ticker respecto del anterior: decide el resaltado de su fila. */
enum class Move { UP, DOWN, FLAT }

/** Una fila de la pantalla: el último precio y su movimiento. Inmutable: Compose compara filas para saltarse trabajo. */
data class Quote(val ticker: String, val price: BigDecimal, val move: Move)

/**
 * El estado de la pantalla de precios, sin Compose: se puede probar en la JVM. `apply` devuelve un tablero nuevo donde
 * **solo cambia la fila del tick** y las demás son las mismas instancias. `Quote` es estable para el compilador de
 * Compose (solo `val` de tipos estables; medido: trata `BigDecimal` como estable), así que una fila se salta si recibe un
 * `Quote` igual por `equals`, aunque sea otra instancia. Con un tipo inestable ([LiveQuote]) se compara por identidad.
 */
data class PriceBoard(val quotes: List<Quote>) {

    fun apply(tick: Tick): PriceBoard = PriceBoard(
        quotes.map { q ->
            if (q.ticker != tick.ticker) q
            else q.copy(price = tick.price, move = moveOf(q.price, tick.price))
        },
    )

    /** La versión que recrea todas las filas en cada tick: mismos datos, otra identidad (ver las pruebas de recomposición). */
    fun applyCopyingAll(tick: Tick): PriceBoard = PriceBoard(apply(tick).quotes.map { it.copy() })

    companion object {
        fun of(prices: Map<String, BigDecimal>) = PriceBoard(prices.map { (t, p) -> Quote(t, p, Move.FLAT) })

        fun moveOf(before: BigDecimal, after: BigDecimal): Move = when (after.compareTo(before)) {
            1 -> Move.UP
            -1 -> Move.DOWN
            else -> Move.FLAT
        }
    }
}

/**
 * Una fila **inestable**: tiene un `var`, así que Compose no puede confiar en que no cambie por dentro. Con *strong
 * skipping* (el modo por defecto del compilador de Compose en Kotlin 2.x) los parámetros inestables se comparan por
 * identidad (`===`): una instancia nueva con los mismos datos recompone la fila.
 */
class LiveQuote(val ticker: String, var price: BigDecimal) {
    fun copy() = LiveQuote(ticker, price)
}
