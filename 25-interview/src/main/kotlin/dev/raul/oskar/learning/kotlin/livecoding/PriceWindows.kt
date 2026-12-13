package dev.raul.oskar.learning.kotlin.livecoding

import dev.raul.oskar.learning.kotlin.cases.Tick
import java.math.BigDecimal

// Problema 1 (Mercado), resuelto como en vivo: "dado el feed de un ticker, ¿cuál es el mayor rango de precio
// (máximo − mínimo) dentro de cualquier ventana de k ticks consecutivos?".
//
// Cómo se narra (lo que se dice mientras se escribe):
//  1. Repetir el problema con un ejemplo chico y preguntar los bordes: ¿k mayor que la lista? ¿lista vacía? ¿k = 1?
//  2. Dar primero la solución obvia y su costo: `windowed(k)` + max/min por ventana → O(n·k). Escribirla: sirve de
//     referencia para probar la rápida (`widestRangeNaive`).
//  3. Mejorar: dos colas monótonas (máximos y mínimos) que se actualizan al entrar y salir un tick → O(n).
//  4. Probar con el ejemplo, los bordes y la referencia.

/** La versión directa, O(n·k): fácil de explicar y de verificar. `null` si no hay ninguna ventana completa. */
fun widestRangeNaive(ticks: List<Tick>, k: Int): BigDecimal? {
    require(k > 0) { "k debe ser positivo, llegó $k" }
    return ticks.map { it.price }.windowed(k).maxOfOrNull { w -> w.max() - w.min() }
}

/**
 * La versión O(n) con dos colas monótonas de índices (`ArrayDeque`): `maxs` guarda índices con precios
 * decrecientes (el frente es el máximo de la ventana) y `mins` con precios crecientes. Cada índice entra y sale una
 * vez de cada cola.
 */
fun widestRange(ticks: List<Tick>, k: Int): BigDecimal? {
    require(k > 0) { "k debe ser positivo, llegó $k" }
    if (ticks.size < k) return null
    val prices = ticks.map { it.price }
    val maxs = ArrayDeque<Int>()
    val mins = ArrayDeque<Int>()
    var best: BigDecimal? = null
    for ((i, p) in prices.withIndex()) {
        while (maxs.isNotEmpty() && prices[maxs.last()] <= p) maxs.removeLast()
        while (mins.isNotEmpty() && prices[mins.last()] >= p) mins.removeLast()
        maxs.addLast(i)
        mins.addLast(i)
        if (maxs.first() <= i - k) maxs.removeFirst()          // salió de la ventana por la izquierda
        if (mins.first() <= i - k) mins.removeFirst()
        if (i >= k - 1) {
            val range = prices[maxs.first()] - prices[mins.first()]
            if (best == null || range > best) best = range
        }
    }
    return best
}
