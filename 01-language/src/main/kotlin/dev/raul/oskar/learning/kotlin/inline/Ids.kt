package dev.raul.oskar.learning.kotlin.inline

import dev.raul.oskar.learning.kotlin.basics.Money

// value class: un tipo distinto en compilación que en runtime es el valor que envuelve (un String, un long).
// El TransferId de la lección oop es el tercer identificador del Banco con este patrón.

/**
 * Número de cuenta del Banco (`ACC-` + 8 dígitos + 2 de control, docs/Casos.md). En las firmas de la JVM es un
 * `String`: no hay un objeto `AccountId` por cuenta. La validación de `init` sí corre en cada construcción.
 */
@JvmInline
value class AccountId(val value: String) {
    init {
        require(PATTERN.matches(value)) { "cuenta inválida: $value" }
    }

    override fun toString(): String = value

    companion object {
        private val PATTERN = Regex("""ACC-\d{8}-\d{2}""")
    }
}

/**
 * Centavos como `Long`: aritmética exacta y barata. En runtime es un `long` primitivo salvo cuando se usa como
 * nullable (`Cents?`), como genérico (`List<Cents>`) o como interfaz (`Comparable<Cents>`): ahí se boxea.
 */
@JvmInline
value class Cents(val value: Long) : Comparable<Cents> {
    operator fun plus(other: Cents): Cents = Cents(Math.addExact(value, other.value))
    operator fun minus(other: Cents): Cents = Cents(Math.subtractExact(value, other.value))
    operator fun times(quantity: Long): Cents = Cents(Math.multiplyExact(value, quantity))
    operator fun unaryMinus(): Cents = Cents(Math.negateExact(value))
    override fun compareTo(other: Cents): Int = value.compareTo(other.value)

    val isNegative: Boolean get() = value < 0

    fun toMoney(): Money = Money.ofCents(value)

    override fun toString(): String = toMoney().toString()

    companion object {
        val ZERO = Cents(0)

        /** De `Money` (escala 2) a centavos, sin perder nada: `19.99 USD` → `Cents(1999)`. */
        fun of(money: Money): Cents = Cents(money.amount.movePointRight(money.currency.defaultFractionDigits).longValueExact())
    }
}

/** Un movimiento de un asiento: la cuenta y el monto (positivo = débito, negativo = crédito). */
data class Posting(val account: AccountId, val amount: Cents)
