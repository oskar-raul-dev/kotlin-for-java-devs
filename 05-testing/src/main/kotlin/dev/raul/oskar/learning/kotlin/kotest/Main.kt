package dev.raul.oskar.learning.kotlin.kotest

import dev.raul.oskar.learning.kotlin.cases.OrderBook
import io.kotest.common.ExperimentalKotest
import io.kotest.property.PropTestConfig
import io.kotest.property.PropertyTesting
import io.kotest.property.checkAll
import io.kotest.property.forAll
import kotlinx.coroutines.runBlocking

/** `./gradlew -p 05-testing run -Plesson=kotest`: las propiedades del libro corridas fuera de una prueba. */
@OptIn(ExperimentalKotest::class)
fun main() = runBlocking {
    PropertyTesting.shouldPrintShrinkSteps = false
    var sequences = 0
    var orders = 0
    checkAll(1_000, Generators.orderSequence()) { seq ->
        sequences++
        orders += seq.size
        check(BookProperties.neverCrossed(seq) && BookProperties.quantityConserved(seq) && BookProperties.fifoWithinPrice(seq))
    }
    println("Libro correcto: las 3 propiedades en $sequences secuencias ($orders órdenes)")

    val failure = runCatching {
        forAll(PropTestConfig(seed = 20261013), Generators.orderSequence()) { seq ->
            BookProperties.neverCrossed(seq, OrderBook(BookProperties.buggyRule))
        }
    }.exceptionOrNull()
    println("Libro con el error sembrado (`>` en vez de `>=`):")
    println(failure?.message?.lines()?.take(6)?.joinToString("\n") { "  $it" })
}
