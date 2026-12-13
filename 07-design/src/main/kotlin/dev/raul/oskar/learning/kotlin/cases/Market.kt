package dev.raul.oskar.learning.kotlin.cases

import java.math.BigDecimal

// Copias mínimas del caso Mercado (docs/Casos.md): lado, orden y tick. Datos inventados.

enum class Side { BUY, SELL }

/** Una orden límite: ticker, lado, precio por acción y cantidad. `notional` = precio × cantidad. */
data class Order(val id: Long, val symbol: String, val side: Side, val price: Money, val quantity: Long) {
    init {
        require(quantity > 0) { "cantidad debe ser positiva: $quantity" }
    }

    val notional: Money get() = price * quantity
}

/** Un precio observado de un ticker. */
data class Tick(val symbol: String, val price: BigDecimal)
