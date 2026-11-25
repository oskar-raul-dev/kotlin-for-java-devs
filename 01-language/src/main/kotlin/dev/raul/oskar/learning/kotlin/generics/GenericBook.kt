package dev.raul.oskar.learning.kotlin.generics

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.oop.LimitOrder
import dev.raul.oskar.learning.kotlin.oop.Order
import dev.raul.oskar.learning.kotlin.oop.Side

/**
 * Un libro de órdenes genérico sobre las órdenes de `oop`: `OrderBook<LimitOrder>` solo acepta órdenes con límite y
 * devuelve `LimitOrder` sin casts; `OrderBook<Order>` acepta las dos. La cota `O : Order` deja usar `side` y
 * `notional()` dentro de la clase.
 *
 * Es invariante a propósito: lee (`orders`) y escribe (`add`), así que `OrderBook<LimitOrder>` no es un
 * `OrderBook<Order>`. Si lo fuera, se le podría agregar una `MarketOrder` a un libro de solo órdenes con límite.
 */
class OrderBook<O : Order> {
    /** Alias anidado [2.3]: visible como `OrderBook.Ladder` (no captura `O`: los alias anidados no pueden). */
    typealias Ladder = Map<Side, Int>

    private val orders = mutableListOf<O>()

    fun add(order: O): OrderBook<O> = apply { orders += order }

    fun orders(side: Side): List<O> = orders.filter { it.side == side }

    /** Monto comprometido: las órdenes a mercado no suman (su `notional()` es `null`). */
    fun committed(): Money = orders.mapNotNull { it.notional() }.fold(Money.zero()) { acc, m -> acc + m }

    fun ladder(): Ladder = orders.groupingBy { it.side }.eachCount()

    /** Una función genérica dentro de una clase genérica: `R` es de la función, `O` de la clase. */
    fun <R> map(transform: (O) -> R): List<R> = orders.map(transform)
}

/** Solo un libro de órdenes con límite tiene "mejor precio": una extensión sobre el tipo concreto. */
fun OrderBook<LimitOrder>.bestBid(): Money? = orders(Side.BUY).maxOfOrNull { it.limit }

/** Lee cualquier libro, sea del tipo que sea: proyección estrella, porque solo se consulta. */
fun totalOrders(book: OrderBook<*>): Int = Side.entries.sumOf { book.orders(it).size }
