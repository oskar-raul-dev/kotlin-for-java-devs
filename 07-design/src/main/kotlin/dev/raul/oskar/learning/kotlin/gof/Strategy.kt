package dev.raul.oskar.learning.kotlin.gof

import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Order
import java.math.BigDecimal

// Strategy: en Java, una interfaz y una clase por regla (gof/java/Commissions.java). En Kotlin, una función.

/**
 * La regla de comisión del Mercado como `fun interface`: se escribe con una lambda desde Kotlin y Java la implementa
 * como cualquier interfaz (las clases de gof/java la implementan).
 */
fun interface CommissionRule {
    fun commission(order: Order): Money
}

/** Las tres reglas, cada una en una línea. */
val flat: CommissionRule = CommissionRule { Money.of("1.00", it.price.currency) }
fun percentOf(rate: String): CommissionRule = CommissionRule { it.notional.percent(BigDecimal(rate)) }
fun tiered(threshold: Money, below: CommissionRule, above: CommissionRule): CommissionRule =
    CommissionRule { if (it.notional < threshold) below.commission(it) else above.commission(it) }

/**
 * La trampa: una lambda no tiene nombre en los logs (`toString()` da algo como `…$$Lambda/0x…`). Si la estrategia tiene
 * identidad (se configura, se audita, se muestra), un `enum` con nombre es mejor.
 */
enum class NamedCommission(private val rule: CommissionRule) : CommissionRule by rule {
    FLAT(flat),
    HALF_PERCENT(percentOf("0.5")),
}
