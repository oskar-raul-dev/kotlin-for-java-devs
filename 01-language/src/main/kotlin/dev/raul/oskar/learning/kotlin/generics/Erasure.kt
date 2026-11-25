package dev.raul.oskar.learning.kotlin.generics

import dev.raul.oskar.learning.kotlin.json.MarketEvent
import dev.raul.oskar.learning.kotlin.json.Trade
import dev.raul.oskar.learning.kotlin.json.lenientJson

// Borrado de tipos (igual que en Java) y `reified`, que lo evita dentro de una función inline.

/**
 * El borrado es el de Java: en runtime una `ArrayList<Trade>` y una `ArrayList<String>` son la misma clase.
 * Por eso `x is List<Trade>` no compila (solo `x is List<*>`).
 */
fun sameClassAtRuntime(): Boolean = arrayListOf<Trade>().javaClass == arrayListOf<String>().javaClass

/** Al estilo Java: el tipo viaja como un parámetro `Class<T>` extra porque `T` no existe en runtime. */
fun <T : MarketEvent> onlyOfClass(events: List<MarketEvent>, type: Class<T>): List<T> =
    events.filter { type.isInstance(it) }.map { type.cast(it) }

/**
 * Con `reified`, `T` sí existe en runtime dentro de la función: el compilador copia el cuerpo en cada llamada (por
 * eso exige `inline`) y pone el tipo concreto. `is T` y `T::class` compilan. Desde Java no se puede llamar.
 */
inline fun <reified T : MarketEvent> List<MarketEvent>.only(): List<T> = filter { it is T }.map { it as T }

/** El nombre de la clase de `T`, sin recibir un `Class`: imposible sin `reified`. */
inline fun <reified T : Any> typeName(): String = T::class.simpleName ?: "?"

/**
 * Decodifica JSON al tipo pedido: `decode<List<Tick>>(texto)`. El serializador se elige en compilación a partir del
 * tipo completo, incluidos sus argumentos (`List<Tick>`, no solo `List`), gracias a `reified`.
 */
inline fun <reified T> decode(text: String): T = lenientJson.decodeFromString(text)

/**
 * Los arreglos de la JVM son covariantes y comprueban cada escritura. Kotlin hace `Array<T>` invariante para que
 * esto no compile sin un cast; con el cast, aparece la `ArrayStoreException` que en Java llega sin aviso.
 */
@Suppress("UNCHECKED_CAST")
fun writeIntoTradeArray(): ArrayStoreException? {
    val trades: Array<Trade?> = arrayOfNulls(1)          // en runtime es un Trade[]
    val anything = trades as Array<Any?>                 // lo que Java permite sin cast: Trade[] es un Object[]
    return try {
        anything[0] = "no soy un trade"
        null
    } catch (e: ArrayStoreException) {
        e
    }
}
