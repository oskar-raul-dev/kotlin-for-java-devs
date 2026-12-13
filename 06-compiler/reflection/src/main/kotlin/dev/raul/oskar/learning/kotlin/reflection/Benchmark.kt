package dev.raul.oskar.learning.kotlin.reflection

import java.time.LocalDate

/** Filas sintéticas del ledger (determinísticas). Una de cada tres sin `memo` y una de cada cinco sin `currency`. */
fun ledgerRows(count: Int): List<Map<String, Any?>> = List(count) { i ->
    buildMap {
        put("id", i.toLong())
        put("description", "Asiento $i")
        put("bookedOn", LocalDate.of(2026, 1, 1).plusDays((i % 365).toLong()))
        if (i % 3 != 0) put("memo", "nota $i")
        if (i % 5 != 0) put("currency", "EUR")
    }
}

/**
 * Una medición casera, sin JMH: unas rondas de calentamiento (para que el JIT compile el camino caliente) y luego la
 * mejor de varias repeticiones, en nanosegundos por fila. Sirve para comparar órdenes de magnitud, no para publicar.
 */
fun nanosPerRow(rows: List<Map<String, Any?>>, warmups: Int = 3, repetitions: Int = 5, mapper: (Map<String, Any?>) -> Any): Double {
    var sink = 0
    repeat(warmups) { rows.forEach { sink += mapper(it).hashCode() } }
    val best = (1..repetitions).minOf {
        val start = System.nanoTime()
        rows.forEach { sink += mapper(it).hashCode() }
        System.nanoTime() - start
    }
    check(sink != 42) // que el JIT no descarte el trabajo
    return best.toDouble() / rows.size
}
