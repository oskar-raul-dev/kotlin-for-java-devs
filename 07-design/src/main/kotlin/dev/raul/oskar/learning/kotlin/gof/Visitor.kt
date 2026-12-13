package dev.raul.oskar.learning.kotlin.gof

import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Order

// Visitor (y Command): en Java, una jerarquía con accept() y una interfaz Visitor con un método por tipo (doble
// despacho, gof/java/Commands.java). En Kotlin, un tipo sellado y un `when` exhaustivo.

/** Los comandos del libro de órdenes, como datos. */
sealed interface OrderCommand {
    data class Place(val order: Order) : OrderCommand
    data class Cancel(val orderId: Long) : OrderCommand
    data class Amend(val orderId: Long, val price: Money) : OrderCommand
}

/**
 * Aplicar un comando: el `when` sobre un tipo sellado es exhaustivo, así que agregar un comando nuevo no compila hasta
 * cubrirlo aquí (y en cada `when`): es el problema de la expresión al revés que el Visitor clásico.
 */
fun Map<Long, Order>.apply(command: OrderCommand): Map<Long, Order> = when (command) {
    is OrderCommand.Place -> this + (command.order.id to command.order)
    is OrderCommand.Cancel -> this - command.orderId
    is OrderCommand.Amend -> this[command.orderId]?.let { this + (it.id to it.copy(price = command.price)) } ?: this
}

/** Otra "operación sobre la jerarquía" (lo que en Java sería otro Visitor): una línea de log por comando. */
fun OrderCommand.describe(): String = when (this) {
    is OrderCommand.Place -> "PLACE ${order.id} ${order.side} ${order.quantity} ${order.symbol} @ ${order.price}"
    is OrderCommand.Cancel -> "CANCEL $orderId"
    is OrderCommand.Amend -> "AMEND $orderId @ $price"
}
