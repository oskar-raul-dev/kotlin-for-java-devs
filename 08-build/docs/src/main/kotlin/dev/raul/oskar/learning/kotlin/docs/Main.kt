package dev.raul.oskar.learning.kotlin.docs

import java.math.BigDecimal
import java.time.LocalDate

/** `./gradlew -p 08-build :docs:run --console=plain`: la API documentada, en uso (ejemplos en src/samples). */
fun main() {
    val ledger = InMemoryLedger(mapOf("ACC-1" to Money.of("100.00"), "ACC-2" to Money.ofCents(2500)))
    val entry = ledger.transfer("ACC-1", "ACC-2", Money.of("10.005"))
    println("Asiento $entry: ACC-1 = ${ledger.balance("ACC-1")}, ACC-2 = ${ledger.balance("ACC-2")}")
    val day = LocalDate.of(2026, 10, 5)
    val ticks = listOf("140.10", "141.30", "139.80").map { Tick("NVDA", day, BigDecimal(it)) }
    println("Vela: ${candles(ticks, "NVDA").single()}")
    println("El sitio: ./gradlew -p 08-build :docs:dokkaGenerate → docs/build/dokka/html/index.html")
}
