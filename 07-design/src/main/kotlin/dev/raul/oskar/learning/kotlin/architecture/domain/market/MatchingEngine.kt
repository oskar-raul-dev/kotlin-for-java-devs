package dev.raul.oskar.learning.kotlin.architecture.domain.market

import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Order
import dev.raul.oskar.learning.kotlin.cases.Side

/** Una ejecución: comprador, vendedor, precio (el de la orden que esperaba en el libro) y cantidad. */
data class Trade(val buyOrder: Long, val sellOrder: Long, val price: Money, val quantity: Long)

/** Puerto de salida del motor: dónde quedan las ejecuciones. */
fun interface TradeSink {
    fun record(trade: Trade)
}

/**
 * El motor de emparejamiento del Mercado como núcleo sin dependencias: prioridad precio-tiempo, ejecución al precio de
 * la orden que reposaba. No sabe de bases ni de HTTP; solo recibe órdenes y avisa ejecuciones por su puerto.
 */
class MatchingEngine(private val trades: TradeSink) {
    private val bids = mutableListOf<Order>()   // compras: mejor precio primero, luego llegada
    private val asks = mutableListOf<Order>()   // ventas: menor precio primero, luego llegada

    fun submit(order: Order) {
        var remaining = order.quantity
        val opposite = if (order.side == Side.BUY) asks else bids
        while (remaining > 0 && opposite.isNotEmpty() && crosses(order, opposite.first())) {
            val resting = opposite.first()
            val qty = minOf(remaining, resting.quantity)
            val (buy, sell) = if (order.side == Side.BUY) order to resting else resting to order
            trades.record(Trade(buy.id, sell.id, resting.price, qty))
            remaining -= qty
            if (qty == resting.quantity) opposite.removeAt(0) else opposite[0] = resting.copy(quantity = resting.quantity - qty)
        }
        if (remaining > 0) rest(order.copy(quantity = remaining))
    }

    fun bestBid(): Money? = bids.firstOrNull()?.price
    fun bestAsk(): Money? = asks.firstOrNull()?.price

    private fun crosses(incoming: Order, resting: Order): Boolean =
        if (incoming.side == Side.BUY) incoming.price >= resting.price else incoming.price <= resting.price

    private fun rest(order: Order) {
        val book = if (order.side == Side.BUY) bids else asks
        val index = book.indexOfFirst { if (order.side == Side.BUY) order.price > it.price else order.price < it.price }
        if (index < 0) book += order else book.add(index, order)
    }
}
