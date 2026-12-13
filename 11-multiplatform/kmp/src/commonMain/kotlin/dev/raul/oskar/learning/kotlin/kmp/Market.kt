package dev.raul.oskar.learning.kotlin.kmp

import kotlin.time.Instant

// El Mercado en código común: los cinco tickers inventados, ticks, órdenes límite y un libro de órdenes. En la JVM el
// libro usaría TreeMap y ArrayDeque; TreeMap no existe en commonMain, así que cada lado es una lista ordenada de
// niveles que se mantiene con búsqueda binaria.

val TICKERS = listOf("ACME", "ORBX", "LUMA", "KAPA", "NUBE")

/** Precio de referencia de cada ticker (inventado, el mismo de las otras secciones). */
val REFERENCE_PRICES: Map<String, Cents> = mapOf(
    "ACME" to Cents(10_000), "ORBX" to Cents(4_250), "LUMA" to Cents(1_820), "KAPA" to Cents(25_000), "NUBE" to Cents(735),
)

/** `kotlin.time.Instant` es de la stdlib desde 2.3: en commonMain no hace falta java.time ni kotlinx-datetime. */
data class Tick(val symbol: String, val at: Instant, val price: Cents, val volume: Long) {
    init {
        require(price.value > 0) { "precio no positivo: $price" }
        require(volume >= 0) { "volumen negativo: $volume" }
    }
}

enum class Side { BUY, SELL }

data class LimitOrder(val id: Long, val side: Side, val price: Cents, val quantity: Long) {
    init {
        require(quantity > 0) { "cantidad no positiva: $quantity" }
        require(price.value > 0) { "precio no positivo: $price" }
    }
}

data class Execution(val buyId: Long, val sellId: Long, val price: Cents, val quantity: Long)

/** Precio y luego orden de llegada: la orden que esperaba fija el precio de la ejecución. */
class OrderBook {
    private class Level(val price: Cents, val queue: ArrayDeque<Pair<LimitOrder, Long>> = ArrayDeque())

    // Compras de mayor a menor, ventas de menor a mayor: el mejor precio siempre en el índice 0.
    private val bids = mutableListOf<Level>()
    private val asks = mutableListOf<Level>()

    fun bestBid(): Cents? = bids.firstOrNull()?.price
    fun bestAsk(): Cents? = asks.firstOrNull()?.price

    fun submit(order: LimitOrder): List<Execution> {
        val executions = mutableListOf<Execution>()
        val opposite = if (order.side == Side.BUY) asks else bids
        var remaining = order.quantity
        while (remaining > 0 && opposite.isNotEmpty()) {
            val level = opposite.first()
            val crosses = if (order.side == Side.BUY) order.price >= level.price else order.price <= level.price
            if (!crosses) break
            val (resting, left) = level.queue.removeFirst()
            val qty = minOf(remaining, left)
            executions += if (order.side == Side.BUY) Execution(order.id, resting.id, level.price, qty)
            else Execution(resting.id, order.id, level.price, qty)
            remaining -= qty
            if (left > qty) level.queue.addFirst(resting to left - qty)
            if (level.queue.isEmpty()) opposite.removeAt(0)
        }
        if (remaining > 0) rest(order, remaining)
        return executions
    }

    private fun rest(order: LimitOrder, quantity: Long) {
        val side = if (order.side == Side.BUY) bids else asks
        // binarySearch con un comparador que respeta el orden de cada lado (descendente en compras)
        val index = side.binarySearch { if (order.side == Side.BUY) order.price.compareTo(it.price) else it.price.compareTo(order.price) }
        val level = if (index >= 0) side[index] else Level(order.price).also { side.add(-index - 1, it) }
        level.queue.addLast(order to quantity)
    }
}

/** Una posición: cantidad y costo promedio ponderado. */
data class Position(val symbol: String, val quantity: Long, val averageCost: Cents) {
    fun marketValue(last: Cents): Cents = last * quantity
    fun unrealizedPnl(last: Cents): Cents = (last - averageCost) * quantity
}
