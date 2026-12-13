package dev.raul.oskar.learning.kotlin.kotest

import dev.raul.oskar.learning.kotlin.cases.Order
import dev.raul.oskar.learning.kotlin.cases.OrderBook
import dev.raul.oskar.learning.kotlin.cases.Side
import dev.raul.oskar.learning.kotlin.cases.Trade
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.core.spec.style.StringSpec
import io.kotest.datatest.withData
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

/** Los mismos ejemplos del libro en otros estilos de Kotest, y `withData` (el `@ParameterizedTest` de Kotest). */
class OrderBookDescribeSpec : DescribeSpec({
    describe("una compra contra una venta en el libro") {
        data class Case(val buyPrice: Long, val sellPrice: Long, val trades: Int)
        // Cada dato es una prueba con nombre propio (el toString del data class).
        withData(Case(10_000, 10_000, 1), Case(10_100, 10_000, 1), Case(9_900, 10_000, 0)) { (buy, sell, expected) ->
            val book = OrderBook()
            book.submit(Order(1, Side.SELL, sell, 5))
            book.submit(Order(2, Side.BUY, buy, 5)).size shouldBe expected
        }
    }
    describe("precio de ejecución") {
        it("es el de la orden que esperaba en el libro") {
            val book = OrderBook()
            book.submit(Order(1, Side.SELL, 10_000, 5))
            book.submit(Order(2, Side.BUY, 10_200, 5)) shouldContainExactly listOf(Trade(2, 1, 10_000, 5))
        }
    }
})

class OrderBookStringSpec : StringSpec({
    "dos ventas al mismo precio se ejecutan por orden de llegada" {
        val book = OrderBook()
        book.submit(Order(1, Side.SELL, 10_000, 3))
        book.submit(Order(2, Side.SELL, 10_000, 3))
        book.submit(Order(3, Side.BUY, 10_000, 4)).map { it.sellId to it.quantity } shouldContainExactly listOf(1L to 3L, 2L to 1L)
        book.resting(Side.SELL) shouldContainExactly listOf(Order(2, Side.SELL, 10_000, 2))
    }
})

class OrderBookBehaviorSpec : BehaviorSpec({
    given("un libro vacío") {
        `when`("llega una compra") {
            val book = OrderBook()
            val trades = book.submit(Order(1, Side.BUY, 10_000, 1))
            then("no hay ejecución y queda como mejor compra") {
                trades.shouldBeEmpty()
                book.bestBid() shouldBe 10_000
            }
        }
    }
})
