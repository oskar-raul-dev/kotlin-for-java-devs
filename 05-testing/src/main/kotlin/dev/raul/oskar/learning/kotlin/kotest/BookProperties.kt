package dev.raul.oskar.learning.kotlin.kotest

import dev.raul.oskar.learning.kotlin.cases.Order
import dev.raul.oskar.learning.kotlin.cases.OrderBook
import dev.raul.oskar.learning.kotlin.cases.Side
import dev.raul.oskar.learning.kotlin.cases.Trade

/**
 * Las tres propiedades del libro de órdenes del temario, como funciones puras sobre una secuencia: cada una dice algo
 * del **dominio** (no "no lanza"). Las pruebas las corren con `checkAll` sobre `Generators.orderSequence`.
 */
object BookProperties {

    /** Corre la secuencia en un libro nuevo y devuelve todas las ejecuciones. */
    fun replay(orders: List<Order>, book: OrderBook = OrderBook()): List<Trade> = orders.flatMap(book::submit)

    /** 1. Nunca queda cruzado: después de **cada** orden, la mejor compra está por debajo de la mejor venta. */
    fun neverCrossed(orders: List<Order>, book: OrderBook = OrderBook()): Boolean =
        orders.all { book.submit(it); !book.isCrossed() }

    /** 2. La cantidad se conserva: lo enviado = lo ejecutado de los dos lados + lo que queda en el libro. */
    fun quantityConserved(orders: List<Order>, book: OrderBook = OrderBook()): Boolean {
        val traded = replay(orders, book).sumOf { it.quantity }
        return orders.sumOf { it.quantity } == 2 * traded + book.restingQuantity()
    }

    /**
     * 3. Dentro de un precio se respeta la llegada: la orden que esperaba (la pasiva, la de id menor) de cada ejecución,
     * agrupada por lado y precio, aparece en orden de id.
     */
    fun fifoWithinPrice(orders: List<Order>, book: OrderBook = OrderBook()): Boolean {
        val sideOf = orders.associate { it.id to it.side }
        return replay(orders, book)
            .map { trade -> minOf(trade.buyId, trade.sellId).let { passive -> Triple(sideOf.getValue(passive), trade.price, passive) } }
            .groupBy({ it.first to it.second }, { it.third })
            .values.all { ids -> ids.zipWithNext().all { (a, b) -> a <= b } }
    }

    /** La regla sembrada con un error: solo ejecuta si la compra paga **más** (olvida el precio igual). */
    val buggyRule: (Long, Long) -> Boolean = { bid, ask -> bid > ask }

    /** La propiedad trivial que no prueba nada: pasa con el libro correcto y con el roto. */
    fun doesNotThrow(orders: List<Order>, book: OrderBook = OrderBook()): Boolean = runCatching { replay(orders, book) }.isSuccess

    fun sides(orders: List<Order>): Map<Side, Int> = orders.groupingBy { it.side }.eachCount()
}
