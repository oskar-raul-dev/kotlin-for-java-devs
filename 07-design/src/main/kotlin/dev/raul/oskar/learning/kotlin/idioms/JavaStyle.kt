package dev.raul.oskar.learning.kotlin.idioms

import dev.raul.oskar.learning.kotlin.cases.Money
import java.util.Optional

// Código del Banco y del Mercado "portado de Java tal cual": compila, pero no pasa una revisión de un equipo Kotlin.
// Cada símbolo tiene su versión idiomática en Idiomatic.kt; las pruebas comparan las dos.

/** Clase de utilidades con métodos "estáticos": en Kotlin es un `object` que nadie necesitaba. */
object MoneyUtils {
    fun format(m: Money): String = m.currency.symbol + " " + m.amount.toPlainString()
}

/** Banderas de estado: nada impide `frozen = true` y `closed = true` a la vez (un estado que no existe). */
class FlaggedAccount(val id: String) {
    var frozen: Boolean = false
    var closed: Boolean = false

    fun canDebit(): Boolean = !frozen && !closed
}

/** Lista mutable expuesta como `List`: el que lee recibe la misma lista que el dueño sigue cambiando. */
class LeakyWatchlist {
    private val items = mutableListOf<String>()
    val symbols: List<String> get() = items
    fun add(symbol: String) {
        items += symbol
    }
}

/** Búsqueda con `Optional`, como en Java: en Kotlin es ruido sobre `T?`. */
class OptionalAccounts(private val byId: Map<String, Money>) {
    fun find(id: String): Optional<Money> = Optional.ofNullable(byId[id])
}

/** Validación con `if` + `throw` de una sola clase de excepción: no distingue culpa del cliente de culpa nuestra. */
fun legacyDebit(balance: Money, amount: Money, frozen: Boolean): Money {
    if (amount.isNegative) throw RuntimeException("monto negativo")
    if (frozen) throw RuntimeException("cuenta congelada")
    return balance - amount
}
