package dev.raul.oskar.learning.kotlin.web

import dev.raul.oskar.learning.kotlin.kmp.Cents

// El motor de comisiones del Mercado (los tramos de 01-language/control), en código común: el mismo para JS y Wasm.

/** Tramos por títulos operados en el mes: a más volumen, menos puntos básicos (1 pb = 0,01 %). */
fun commissionBps(monthlyShares: Long): Int = when (monthlyShares) {
    in Long.MIN_VALUE..-1 -> throw IllegalArgumentException("volumen negativo: $monthlyShares")
    in 0L..<10_000L -> 10
    in 10_000L..<100_000L -> 5
    else -> 2
}

/** La comisión de una operación: nocional × tramo, con un mínimo de 1.00. */
fun commission(price: Cents, quantity: Long, monthlyShares: Long): Cents {
    require(quantity > 0) { "cantidad no positiva: $quantity" }
    val fee = (price * quantity).basisPoints(commissionBps(monthlyShares))
    return maxOf(fee, MINIMUM_FEE)
}

val MINIMUM_FEE = Cents(100)
