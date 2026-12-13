package dev.raul.oskar.learning.kotlin.ksp

import java.time.Instant

/** `./gradlew -p 06-compiler :ksp:app:run --console=plain`: usa el código que generó KSP al compilar. */
fun main() {
    val transfer = buildTransfer {
        from = "ACC-00001234-82"
        to = "ACC-00005678-39"
        amountCents = 12_550
    }
    println("Con el builder generado: $transfer")

    val tick = TickBuilder().apply {
        symbol = "KTLN"; priceCents = 18_234; volume = 300; at = Instant.parse("2026-10-07T14:30:00Z")
    }.build()
    println("Con la clase TickBuilder: $tick")

    println("Falta un campo obligatorio: " + runCatching { buildJournalEntry { id = 1 } }.exceptionOrNull()?.message)
    println("Registro agregado (GeneratedBuilders): ${GeneratedBuilders.names}")
    println("Lo generado está en ksp/app/build/generated/ksp/main/kotlin/")
}
