package dev.raul.oskar.learning.kotlin.livecoding

import dev.raul.oskar.learning.kotlin.cases.Tick
import java.util.PriorityQueue

// Problema 2 (Mercado): "los k tickers con más volumen del día; empate → orden alfabético".
//
// Lo que se dice en voz alta:
//  - El volumen se suma en `Long`: `Int` desborda igual que en Java (la prueba lo muestra con dos ticks grandes).
//  - Ordenar todo es O(m log m) con m tickers; un montículo de tamaño k es O(m log k). Con pocos tickers da igual:
//    se dice, y se elige lo más claro (`sortedWith`) salvo que pidan lo otro.
//  - El resultado es una `data class` con nombres, no un `Pair<String, Long>`.

/** El volumen de un ticker. */
data class Volume(val symbol: String, val total: Long)

/** El orden del ranking: más volumen primero; a igual volumen, el símbolo alfabético. */
val byVolumeDesc: Comparator<Volume> = compareByDescending<Volume> { it.total }.thenBy { it.symbol }

/** Volumen por ticker con `groupingBy` + `fold` en `Long`. */
fun volumes(ticks: List<Tick>): List<Volume> =
    ticks.groupingBy { it.symbol }.fold(0L) { acc, t -> acc + t.qty }.map { (s, v) -> Volume(s, v) }

/** La versión clara: ordenar y tomar k. */
fun topMoversSorted(ticks: List<Tick>, k: Int): List<Volume> {
    require(k >= 0) { "k no puede ser negativo: $k" }
    return volumes(ticks).sortedWith(byVolumeDesc).take(k)
}

/**
 * La versión con montículo de tamaño k: un `PriorityQueue` con el orden **invertido** (el peor del top queda arriba
 * y se descarta cuando llega uno mejor).
 */
fun topMoversHeap(ticks: List<Tick>, k: Int): List<Volume> {
    require(k >= 0) { "k no puede ser negativo: $k" }
    if (k == 0) return emptyList()
    val heap = PriorityQueue(byVolumeDesc.reversed())
    for (v in volumes(ticks)) {
        heap.add(v)
        if (heap.size > k) heap.poll()
    }
    return buildList { while (heap.isNotEmpty()) add(heap.poll()) }.reversed()
}

/** El error que el temario marca: sumar volumen en `Int`. Existe para que la prueba muestre el desborde. */
fun volumeAsInt(ticks: List<Tick>): Int = ticks.sumOf { it.qty }
