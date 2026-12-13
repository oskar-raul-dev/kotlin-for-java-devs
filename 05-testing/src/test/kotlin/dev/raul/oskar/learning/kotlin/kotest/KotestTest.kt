@file:OptIn(ExperimentalKotest::class)

package dev.raul.oskar.learning.kotlin.kotest

import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.OrderBook
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.common.ExperimentalKotest
import io.kotest.matchers.longs.shouldBeLessThanOrEqual as shouldBeAtMost
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.bigdecimal.shouldBeEqualIgnoringScale
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.property.Arb
import io.kotest.property.PropTestConfig
import io.kotest.property.PropertyTesting
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.take
import io.kotest.property.checkAll
import io.kotest.property.forAll
import java.math.BigDecimal

/**
 * Las propiedades del caso con Kotest (estilo `FunSpec`): `Money` del Banco y el `OrderBook` del Mercado, el error
 * sembrado que las propiedades encuentran, la semilla que reproduce y lo que una propiedad trivial no prueba.
 */
class KotestTest : FunSpec({

    // Los pasos del shrinking van a la salida estándar; para la prueba sobra el mensaje final.
    PropertyTesting.shouldPrintShrinkSteps = false

    context("Money") {
        test("a + b - b == a para cualquier par de montos") {
            checkAll(Generators.usd, Generators.usd) { a, b -> (a + b - b) shouldBe a }
        }

        test("ofCents ida y vuelta") {
            checkAll(Generators.cents) { c -> Money.ofCents(c).cents shouldBe c }
        }

        test("una ida y vuelta por Double falla y Kotest achica el caso (no siempre al mínimo)") {
            val error = shouldThrow<AssertionError> {
                checkAll(PropTestConfig(seed = 7), Arb.long(1L..100_000L)) { c ->
                    (Money.ofCents(c).amount.toDouble() * 100).toLong() shouldBe c
                }
            }
            val (shrunk, original) = Regex("""Arg 0: (\d+)L \(shrunk from (\d+)L\)""").find(error.message!!)!!
                .destructured.toList().map(String::toLong)
            // Medido con la semilla 7: falla en 7399 y lo reduce a 1849 (expected:<1849L> but was:<1848L>). El
            // mínimo que falla es 29 (0.29 * 100 = 28.999…): el shrinker de Long prueba algunos candidatos, no todos.
            shrunk shouldBeAtMost original
            shrunk shouldBe 1849L
            (Money.ofCents(shrunk).amount.toDouble() * 100).toLong() shouldNotBe shrunk
        }
    }

    context("OrderBook: las tres propiedades del caso") {
        test("nunca queda cruzado") {
            forAll(1_000, Generators.orderSequence()) { BookProperties.neverCrossed(it) }
        }
        test("la cantidad total se conserva") {
            forAll(1_000, Generators.orderSequence()) { BookProperties.quantityConserved(it) }
        }
        test("el orden de llegada se respeta dentro de un precio") {
            forAll(1_000, Generators.orderSequence()) { BookProperties.fifoWithinPrice(it) }
        }
    }

    context("el error sembrado: `>` en vez de `>=`") {
        test("la propiedad lo encuentra y lo achica, pero el shrinker de listas no llega al mínimo") {
            val error = shouldThrow<AssertionError> {
                forAll(PropTestConfig(seed = 20261013), Generators.orderSequence()) { seq ->
                    BookProperties.neverCrossed(seq, OrderBook(BookProperties.buggyRule))
                }
            }
            val message = error.message!!
            message shouldContain "Repeat this test by using seed 20261013"
            val shrunk = Regex("""Arg 0: \[(.*?)] \(shrunk from \[(.*?)]\)""").find(message)!!
            val (small, original) = shrunk.groupValues.drop(1).map { Regex("Order\\(").findAll(it).count() }
            small shouldBeLessThan original
            // Medido con Kotest 6.2.7: el shrinker de Arb.list quita del principio y del final, no del medio. De 13
            // órdenes llega a 6, aunque el mínimo son 2 (una venta y una compra al mismo precio). El ⚡ pide un Arb
            // propio que llegue a 2 o 3.
            small shouldBe 6
        }

        test("una propiedad trivial (no lanza) pasa también con el libro roto") {
            forAll(1_000, Generators.orderSequence()) { BookProperties.doesNotThrow(it, OrderBook(BookProperties.buggyRule)) }
        }
    }

    test("la misma semilla da los mismos datos: así se reproduce una falla") {
        val first = Generators.orderSequence().take(5, io.kotest.property.RandomSource.seeded(42)).toList()
        val again = Generators.orderSequence().take(5, io.kotest.property.RandomSource.seeded(42)).toList()
        again shouldContainExactly first
    }

    test("shouldBe sobre BigDecimal usa equals: 1.0 no es 1.00") {
        val error = shouldThrow<AssertionError> { BigDecimal("1.0") shouldBe BigDecimal("1.00") }
        error.message!! shouldContain "1.00"
        BigDecimal("1.0") shouldBeEqualIgnoringScale BigDecimal("1.00")
        Money.of("1.0") shouldBe Money.of("1.00")              // Money normaliza la escala al construir
    }

    test("cada lado aparece en las secuencias generadas (si no, la propiedad no probaría cruces)") {
        val sides = Generators.orderSequence().take(200, io.kotest.property.RandomSource.seeded(1)).toList().flatten()
            .let(BookProperties::sides)
        sides.size shouldBe 2
        sides.values.min() shouldBeLessThanOrEqual sides.values.max()
    }
})
