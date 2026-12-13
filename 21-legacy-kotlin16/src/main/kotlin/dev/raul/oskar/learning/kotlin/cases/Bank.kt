package dev.raul.oskar.learning.kotlin.cases

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Currency

/**
 * Copia mínima del Banco (docs/Casos.md, caso A) para el track 1.6, escrita con lo que había en Kotlin 1.6.21. Las
 * cuentas siguen el formato `ACC-XXXXXXXX-YY` del caso; todas son inventadas. El track no depende de ninguna otra
 * sección (decisión 22).
 */
const val ACC_USD = "ACC-00001234-82"
const val ACC_EUR = "ACC-00005678-39"
const val ACC_OPS = "ACC-00009012-28"

/** Monto + moneda, escala de la moneda, HALF_EVEN: el `Money` de la base reducido. */
data class Money(val amount: BigDecimal, val currency: Currency) : Comparable<Money> {
    init {
        require(amount.scale() == currency.defaultFractionDigits) { "escala ${amount.scale()} en $amount" }
    }

    operator fun plus(other: Money): Money = Money(amount + same(other).amount, currency)
    operator fun minus(other: Money): Money = Money(amount - same(other).amount, currency)
    override fun compareTo(other: Money): Int = amount.compareTo(same(other).amount)
    val isNegative: Boolean get() = amount.signum() < 0
    override fun toString(): String = "${amount.toPlainString()} ${currency.currencyCode}"

    private fun same(other: Money): Money {
        require(other.currency == currency) { "monedas distintas: $currency y ${other.currency}" }
        return other
    }

    companion object {
        val USD: Currency = Currency.getInstance("USD")
        val EUR: Currency = Currency.getInstance("EUR")
        fun of(text: String, currency: Currency = USD): Money =
            Money(BigDecimal(text).setScale(currency.defaultFractionDigits, RoundingMode.HALF_EVEN), currency)
    }
}
