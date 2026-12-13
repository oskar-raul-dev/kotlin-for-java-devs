package dev.raul.oskar.learning.kotlin.reflection

import java.time.Instant

/**
 * `./gradlew -p 06-compiler :reflection:run --console=plain`: qué ve cada reflexión y cuánto cuesta el mapper.
 * Con `--args=100000` se mide con menos filas (por defecto, un millón, como pide el ⚡).
 */
fun main(args: Array<String>) {
    // Lo primero de todo: la primera llamada a la reflexión completa paga cargar kotlin-reflect y leer la metadata.
    val tickRow = mapOf("symbol" to "KTLN", "priceCents" to 18_234L, "volume" to 300L, "at" to Instant.parse("2026-10-07T14:30:00Z"))
    val cold = System.nanoTime().also { mapRow(TickRow::class, tickRow) }.let { System.nanoTime() - it }
    val warm = System.nanoTime().also { mapRow(TickRow::class, tickRow) }.let { System.nanoTime() - it }
    println("Primera llamada: %.1f ms · segunda: %.1f µs".format(cold / 1e6, warm / 1e3))
    println("Kotlin ve:  ${kotlinView(JournalEntryRow::class)}")
    println("Java ve:    ${javaView(TickRow::class.java)}")
    println("typeOf:     ${fullType<List<TickRow?>>()}")
    val tick = TickRow("KTLN", 18_234, 300, Instant.parse("2026-10-07T14:30:00Z"))
    println("Referencia: ${TickRow::priceCents.name} = ${TickRow::priceCents.get(tick)}")

    val rows = ledgerRows(args.firstOrNull()?.toInt() ?: 1_000_000)
    val cached = rowMapper<JournalEntryRow>()
    println("Midiendo con ${rows.size} filas (calentamiento 3, mejor de 5)…")
    println("  a mano:                %.1f ns/fila".format(nanosPerRow(rows) { journalEntryByHand(it) }))
    println("  reflexión con caché:   %.1f ns/fila".format(nanosPerRow(rows) { cached.map(it) }))
    println("  reflexión sin caché:   %.1f ns/fila".format(nanosPerRow(rows) { mapRow(JournalEntryRow::class, it) }))
}
