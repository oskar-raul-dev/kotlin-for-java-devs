package dev.raul.oskar.learning.kotlin.cases

import java.math.BigDecimal
import java.math.RoundingMode

/** Monto con moneda, escala 2 y redondeo HALF_EVEN (copia mínima del `Money` de 01-language). */
data class Money(val amount: BigDecimal, val currency: String = "USD") : Comparable<Money> {
    init {
        require(amount.scale() == 2) { "escala 2 esperada: $amount" }
        require(currency.length == 3) { "moneda ISO de 3 letras: $currency" }
    }

    operator fun plus(other: Money): Money = same(other).let { Money(amount + other.amount, currency) }
    operator fun minus(other: Money): Money = same(other).let { Money(amount - other.amount, currency) }
    override fun compareTo(other: Money): Int = same(other).let { amount.compareTo(other.amount) }
    val isPositive: Boolean get() = amount.signum() > 0

    private fun same(other: Money) = require(currency == other.currency) { "monedas distintas: $currency y ${other.currency}" }

    override fun toString() = "$amount $currency"

    companion object {
        fun of(text: String, currency: String = "USD") = Money(BigDecimal(text).setScale(2, RoundingMode.HALF_EVEN), currency)
        fun ofCents(cents: Long, currency: String = "USD") = Money(BigDecimal.valueOf(cents, 2), currency)
    }
}
