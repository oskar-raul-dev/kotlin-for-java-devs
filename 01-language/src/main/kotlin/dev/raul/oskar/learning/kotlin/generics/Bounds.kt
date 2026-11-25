package dev.raul.oskar.learning.kotlin.generics

import dev.raul.oskar.learning.kotlin.basics.Money
import java.io.Serializable

// Cotas (`T : X`, `where`), nulabilidad de T (`T & Any`), argumentos con guion bajo y alias de tipo.

/** Una cota: `T : Comparable<T>` es el `<T extends Comparable<T>>` de Java. Lista vacía → `null`. */
fun <T : Comparable<T>> highest(items: List<T>): T? = items.maxOrNull()

/**
 * Varias cotas con `where` (Java: `<T extends Comparable<T> & Serializable>`). `Money` cumple la primera y no la
 * segunda; `String` y `java.math.BigDecimal` cumplen las dos.
 */
fun <T> highestSerializable(items: List<T>): T? where T : Comparable<T>, T : Serializable = items.maxOrNull()

/**
 * `T` sin cota admite `null` (su cota implícita es `Any?`). `T & Any` [1.7] es "T, pero no nulo" en un uso puntual,
 * sin obligar a todos los llamadores a usar un tipo no nulo como haría `T : Any`.
 */
fun <T> firstPresent(items: List<T>): T & Any =
    items.firstOrNull { it != null } ?: throw NoSuchElementException("no hay elementos no nulos")

/**
 * Argumentos con guion bajo [1.7]: `mixed.valuesOfType<_, Money>()` infiere la clave del receptor y solo se escribe
 * el tipo que no se puede inferir. En Java hay que escribir los dos (`Util.<String, Money>valuesOfType(m)`).
 */
inline fun <K, reified V> Map<K, Any?>.valuesOfType(): Map<K, V> =
    entries.mapNotNull { (k, v) -> if (v is V) k to v else null }.toMap()

/** Un alias de tipo: solo un nombre más corto para un tipo que ya existe. */
typealias Prices = Map<String, Money>

/** Valor de un portafolio con un `Prices`: el alias se usa como el tipo de verdad. */
fun Prices.valueOf(holdings: Map<String, Long>): Money =
    holdings.entries.fold(Money.zero()) { acc, (ticker, quantity) ->
        acc + (this[ticker] ?: throw NoSuchElementException("sin precio para $ticker")) * quantity
    }

/**
 * La trampa: un alias no crea un tipo nuevo. `AccountNumber` es `String`, así que un ticker pasa sin error.
 * Para un tipo distinto hace falta una `value class` (lección `inline`).
 */
typealias AccountNumber = String

fun accountLabel(account: AccountNumber): String = "cuenta $account"
