package dev.raul.oskar.learning.kotlin.generics

import dev.raul.oskar.learning.kotlin.json.MarketEvent
import dev.raul.oskar.learning.kotlin.json.Trade

// Varianza en la declaración (out/in en la clase) y en el uso (out/in en el parámetro), y proyección estrella.

/**
 * Una fuente del feed que solo PRODUCE valores de tipo T: `out T` la hace covariante. Un `Source<Trade>` sirve donde
 * se pide un `Source<MarketEvent>`, sin el `? extends` que Java repite en cada firma que la recibe.
 *
 * Con `out`, T solo puede aparecer en posición de salida (retornos); `fun push(t: T)` no compilaría.
 */
interface Source<out T> {
    /** El siguiente evento, o `null` cuando la fuente se agotó. */
    fun next(): T?
}

/** Una fuente sobre una lista en memoria. `out` también en la clase: si no, `ListSource<Trade>` no sería un `Source<MarketEvent>`. */
class ListSource<out T>(private val items: List<T>) : Source<T> {
    private var index = 0
    override fun next(): T? = items.getOrNull(index++)
}

/**
 * Un suscriptor que solo CONSUME valores de tipo T: `in T` lo hace contravariante. Un `Handler<MarketEvent>` (que sabe
 * manejar cualquier evento) sirve donde se pide un `Handler<Trade>`: es el `Consumer<? super Trade>` de Java.
 */
fun interface Handler<in T> {
    fun handle(event: T)
}

/**
 * Lleva todo lo que produce una fuente a un suscriptor y devuelve cuántos eventos pasaron. Con varianza en la
 * declaración, la firma no necesita comodines: `drain(tradeSource, eventHandler)` compila tal cual (PECS gratis).
 */
fun <T> drain(source: Source<T>, handler: Handler<T>): Int {
    var count = 0
    while (true) {
        val event = source.next() ?: return count
        handler.handle(event)
        count++
    }
}

/**
 * Varianza en el uso: `MutableList` es invariante (lee y escribe), así que se proyecta en cada parámetro.
 * `from` solo se lee (`out`) y `to` solo se escribe (`in`): es exactamente el `Collections.copy` de Java.
 */
fun copyEvents(from: List<out MarketEvent>, to: MutableList<in MarketEvent>): Int {
    from.forEach { to.add(it) }
    return from.size
}

/** Un `Handler<MarketEvent>` que guarda los tickers: sirve para trades, cotizaciones y suspensiones. */
class TickerRecorder : Handler<MarketEvent> {
    val tickers = mutableListOf<String>()
    override fun handle(event: MarketEvent) {
        tickers += event.ticker
    }
}

/** Suma las cantidades de trades. Recibe un `Handler<Trade>`... y le sirve cualquier `Handler` de un supertipo. */
fun feedTrades(trades: List<Trade>, handler: Handler<Trade>): Int = drain(ListSource(trades), handler)

/**
 * Proyección estrella: "una lista de ALGO que no sé". Se puede leer (como `Any?`) pero no escribir: en una
 * `MutableList<*>` el `add` no compila con ningún argumento. No es lo mismo que `MutableList<Any?>`, que acepta todo.
 */
fun describeAll(items: List<*>): List<String> = items.map { item ->
    when (item) {
        null -> "null"
        is MarketEvent -> "${item::class.simpleName}(${item.ticker})"
        else -> item.toString()
    }
}

/** Con `MutableList<*>` solo queda lo que no depende del tipo de los elementos: tamaño, `clear`, `removeAt`. */
fun dropFirst(items: MutableList<*>): Int {
    if (items.isNotEmpty()) items.removeAt(0)
    return items.size
}
