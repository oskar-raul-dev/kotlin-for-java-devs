package dev.raul.oskar.learning.kotlin.kotest

import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Order
import dev.raul.oskar.learning.kotlin.cases.Side
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.enum
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map

/**
 * Generadores (`Arb`) del caso. Un `Arb` sabe dar valores al azar **y** achicarlos (*shrinking*): cuando una propiedad
 * falla, Kotest prueba versiones más chicas del mismo valor hasta encontrar la mínima que sigue fallando.
 */
object Generators {

    /** Centavos entre -1 000 000.00 y 1 000 000.00: incluye cero y negativos (los bordes que uno olvida). */
    val cents: Arb<Long> = Arb.long(-100_000_000L..100_000_000L)

    /** Montos en USD construidos desde centavos: siempre con la escala correcta. */
    val usd: Arb<Money> = cents.map { Money.ofCents(it) }

    /**
     * Una orden sin id: lado, precio en un rango angosto (para que haya cruces) y cantidad. El rango chico es una
     * decisión: con precios entre 1 y 1 000 000 casi nunca se cruzarían dos órdenes y la propiedad no probaría nada.
     */
    private val draft: Arb<Triple<Side, Long, Long>> =
        Arb.bind(Arb.enum<Side>(), Arb.long(9_500L..10_500L), Arb.long(1L..50L)) { side, price, qty -> Triple(side, price, qty) }

    /** Secuencias de hasta [maxSize] órdenes con ids crecientes (el orden de llegada). Se achica quitando órdenes. */
    fun orderSequence(maxSize: Int = 40): Arb<List<Order>> =
        Arb.list(draft, 0..maxSize).map { drafts ->
            drafts.mapIndexed { i, (side, price, qty) -> Order(id = i + 1L, side = side, price = price, quantity = qty) }
        }
}
