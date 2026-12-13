package dev.raul.oskar.learning.kotlin.livecoding

import dev.raul.oskar.learning.kotlin.cases.LedgerMovement
import dev.raul.oskar.learning.kotlin.cases.StatementLine
import dev.raul.oskar.learning.kotlin.cases.Tick
import dev.raul.oskar.learning.kotlin.cases.money
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/** `./gradlew -p 25-interview run -Plesson=livecoding`: los tres problemas resueltos, con datos inventados. */
fun main() {
    val t0 = LocalDateTime.of(2026, 10, 7, 9, 30)
    val prices = listOf("140.10", "141.00", "139.50", "142.20", "141.80", "138.90")
    val nvda = prices.mapIndexed { i, p -> Tick("NVDA", t0.plusMinutes(i.toLong()), money(p), 100 + i) }
    println("Mayor rango en 3 ticks: ${widestRange(nvda, 3)} (directa: ${widestRangeNaive(nvda, 3)})")

    val feed = nvda + listOf(Tick("AAPL", t0, money("230.00"), 900), Tick("MSFT", t0, money("420.00"), 615))
    println("Top 2 por volumen: ${topMoversHeap(feed, 2)}")

    val day = LocalDate.of(2026, 10, 7)
    val statement = listOf(StatementLine(day, money("25.00"), "PAGO A"), StatementLine(day, money("25.00"), "PAGO B"))
    val ledger = listOf(LedgerMovement("ACC-00001234-82", day, money("25.00"), "k-1"))
    println("Conciliación: ${reconcile(statement, ledger)}")

    val attempt = Attempt("Ventana de precios", Duration.ofMinutes(31), rubric.take(4).map { it.name }.toSet())
    println("Puntaje de un intento de 31 minutos: ${score(attempt)}/10")
}
