package dev.raul.oskar.learning.kotlin.docs.samples

import dev.raul.oskar.learning.kotlin.docs.Money

/**
 * Los ejemplos que Dokka copia en la documentación de [Money] (`@sample`). Son funciones normales: compilan con el
 * módulo y DocsTest las corre, así que un ejemplo que deja de funcionar rompe una prueba, no solo el sitio.
 */
object MoneySamples {
    fun create(): Money {
        val price = Money.of("10.505")
        check(price == Money.of("10.50")) // HALF_EVEN: el 5 va al par
        return price
    }

    fun add(): Money {
        val total = Money.of("10.50") + Money.of("0.25")
        check(total == Money.ofCents(1075))
        return total
    }

    fun fromCents(): Money = Money.ofCents(199, "EUR").also { check(it.amount.toPlainString() == "1.99") }
}
