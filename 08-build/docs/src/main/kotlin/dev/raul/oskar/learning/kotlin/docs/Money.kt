package dev.raul.oskar.learning.kotlin.docs

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Un monto exacto en una moneda, con **dos decimales** siempre.
 *
 * A diferencia de Javadoc, KDoc es Markdown: las listas, el código (`Money.of("10.50")`) y los enlaces entre
 * corchetes ([of], [plus], [LedgerPort.transfer]) salen formateados. Una etiqueta HTML no es sintaxis de KDoc, pero
 * Markdown deja pasar HTML en línea: Dokka copia este <p> sin escaparlo y el navegador lo toma como un párrafo.
 *
 * - Se crea con [of] (desde texto) u [ofCents] (desde centavos).
 * - Dos montos solo se suman si tienen la misma moneda.
 *
 * @property amount el valor, con escala 2 (`HALF_EVEN` al normalizar).
 * @property currency el código ISO 4217 de tres letras.
 * @sample dev.raul.oskar.learning.kotlin.docs.samples.MoneySamples.create
 */
data class Money(val amount: BigDecimal, val currency: String) {
    init {
        require(amount.scale() == 2) { "escala ${amount.scale()}: usa Money.of" }
        require(currency.length == ISO_LENGTH) { "moneda inválida: $currency" }
    }

    /**
     * La suma de dos montos de la misma moneda.
     *
     * @param other el otro monto.
     * @return un monto nuevo; los dos de entrada no cambian.
     * @throws IllegalArgumentException si las monedas difieren (para quien llama desde Java, también va en `@Throws`).
     * @sample dev.raul.oskar.learning.kotlin.docs.samples.MoneySamples.add
     */
    @Throws(IllegalArgumentException::class)
    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "$currency + ${other.currency}" }
        return Money(amount + other.amount, currency)
    }

    /** Fábricas que normalizan la escala. */
    companion object {
        private const val ISO_LENGTH = 3

        /**
         * Un monto desde su texto, redondeado a dos decimales con `HALF_EVEN`.
         *
         * @sample dev.raul.oskar.learning.kotlin.docs.samples.MoneySamples.create
         */
        fun of(text: String, currency: String = "USD"): Money = Money(normalize(BigDecimal(text)), currency)

        /**
         * Un monto desde centavos, sin redondeo posible.
         *
         * @sample dev.raul.oskar.learning.kotlin.docs.samples.MoneySamples.fromCents
         */
        fun ofCents(cents: Long, currency: String = "USD"): Money = Money(BigDecimal.valueOf(cents, 2), currency)
    }
}

/** No es API pública: no aparece en el sitio de Dokka. */
internal fun normalize(value: BigDecimal): BigDecimal = value.setScale(2, RoundingMode.HALF_EVEN)
