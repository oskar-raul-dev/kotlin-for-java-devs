package dev.raul.oskar.learning.kotlin.cases

import java.util.ArrayDeque
import java.util.TreeMap

/**
 * Lo mínimo del Mercado (docs/Casos.md, caso B) que usan las lecciones de `05-testing`: un libro de órdenes con su
 * motor de emparejamiento (precio y luego orden de llegada) y las velas de los ticks. Tickers y precios inventados.
 * Los precios del libro van en centavos (`Long`) para que los generadores de Kotest sean simples.
 */
enum class Side { BUY, SELL }

/** Una orden límite. Los ids crecen con el orden de llegada (lo que permite comprobar la prioridad temporal). */
data class Order(val id: Long, val side: Side, val price: Long, val quantity: Long) {
    init {
        require(price > 0) { "precio no positivo: $price" }
        require(quantity > 0) { "cantidad no positiva: $quantity" }
    }
}

/** Una ejecución: siempre al precio de la orden que estaba en el libro (la que esperaba). */
data class Trade(val buyId: Long, val sellId: Long, val price: Long, val quantity: Long)

/**
 * El libro de órdenes. [crosses] decide si una compra a `bid` y una venta a `ask` se ejecutan; la regla correcta es
 * `bid >= ask`. Las pruebas de la lección kotest siembran un error pasando otra (`>` en vez de `>=`) y dejan que las
 * propiedades lo encuentren.
 */
class OrderBook(private val crosses: (bid: Long, ask: Long) -> Boolean = { bid, ask -> bid >= ask }) {
    private class Resting(val order: Order, var remaining: Long)

    private val bids = TreeMap<Long, ArrayDeque<Resting>>(reverseOrder())
    private val asks = TreeMap<Long, ArrayDeque<Resting>>()

    /** Empareja la orden contra el lado contrario y deja en el libro lo que sobre. Devuelve las ejecuciones. */
    fun submit(order: Order): List<Trade> {
        val trades = mutableListOf<Trade>()
        val opposite = if (order.side == Side.BUY) asks else bids
        var remaining = order.quantity
        while (remaining > 0 && opposite.isNotEmpty()) {
            val (price, level) = opposite.firstEntry()
            val matches = if (order.side == Side.BUY) crosses(order.price, price) else crosses(price, order.price)
            if (!matches) break
            val head = level.peekFirst()
            val qty = minOf(remaining, head.remaining)
            trades += if (order.side == Side.BUY) Trade(order.id, head.order.id, price, qty) else Trade(head.order.id, order.id, price, qty)
            remaining -= qty
            head.remaining -= qty
            if (head.remaining == 0L) level.pollFirst()
            if (level.isEmpty()) opposite.remove(price)
        }
        if (remaining > 0) {
            val own = if (order.side == Side.BUY) bids else asks
            own.getOrPut(order.price) { ArrayDeque() }.addLast(Resting(order, remaining))
        }
        return trades
    }

    fun bestBid(): Long? = bids.firstEntry()?.key
    fun bestAsk(): Long? = asks.firstEntry()?.key

    /** Cruzado = la mejor compra paga lo mismo o más que la mejor venta: no debería quedar nunca así. */
    fun isCrossed(): Boolean {
        val bid = bestBid() ?: return false
        val ask = bestAsk() ?: return false
        return bid >= ask
    }

    /** Cantidad que sigue en el libro, de los dos lados. */
    fun restingQuantity(): Long = (bids.values + asks.values).sumOf { level -> level.sumOf { it.remaining } }

    /** Las órdenes de un lado con su cantidad pendiente, en prioridad (mejor precio primero, luego llegada). */
    fun resting(side: Side): List<Order> = (if (side == Side.BUY) bids else asks).values.flatMap { level ->
        level.map { it.order.copy(quantity = it.remaining) }
    }
}

/** Un precio observado en un instante (milisegundos desde el inicio de la sesión). */
data class Tick(val ticker: String, val atMillis: Long, val price: Money)

/** Una vela OHLC de un intervalo. */
data class Candle(val ticker: String, val startMillis: Long, val open: Money, val high: Money, val low: Money, val close: Money, val ticks: Int)

/** Velas por intervalo de [bucketMillis], por ticker y en orden de tiempo. */
fun candles(ticks: List<Tick>, bucketMillis: Long): List<Candle> =
    ticks.sortedBy { it.atMillis }
        .groupBy { it.ticker to it.atMillis / bucketMillis * bucketMillis }
        .map { (key, group) ->
            Candle(key.first, key.second, group.first().price, group.maxOf { it.price }, group.minOf { it.price }, group.last().price, group.size)
        }
        .sortedWith(compareBy({ it.ticker }, { it.startMillis }))
