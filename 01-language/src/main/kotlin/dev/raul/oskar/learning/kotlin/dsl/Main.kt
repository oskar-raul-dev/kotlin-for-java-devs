package dev.raul.oskar.learning.kotlin.dsl

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.exceptions.UnbalancedEntry
import dev.raul.oskar.learning.kotlin.oop.Position
import java.time.LocalDate

fun main() {
    val day = LocalDate.of(2026, 3, 2)

    println("== Builder del asiento ==")
    val fee = journalEntry(day) {
        memo = "comisión de mantenimiento"
        debit("EXP-FEES", "12.50")
        credit("ACC-1", "12.50")
    }
    println(fee)
    val unbalanced = runCatching { journalEntry(day) { debit("ACC-1", "10.00"); credit("ACC-2", "9.99") } }
    println("desbalanceado: ${(unbalanced.exceptionOrNull() as UnbalancedEntry).message}")

    println("\n== Diario con @DslMarker ==")
    val entries = journal {
        entry(day) { memo = "depósito"; debit("CASH", "100.00"); credit("ACC-1", "100.00") }
        entry(day.plusDays(1)) { memo = "retiro"; debit("ACC-1", "40.00"); credit("CASH", "40.00") }
    }
    println("${entries.size} asientos: ${entries.map { it.memo }}")

    println("\n== Parámetros de contexto [2.4] ==")
    val log = AuditLog()
    inTransaction("TX-1", log) { entries.forEach { post(it) } }
    log.lines.forEach { println("  $it") }

    println("\n== buildString, buildList y \$\$ [2.2] ==")
    val positions = listOf(
        Position("ACME", 10, Money.of("100.00")).apply { lastPrice = Money.of("112.40") },
        Position("ORBX", 5, Money.of("50.00")).apply { lastPrice = Money.of("47.00") },
    )
    println(portfolioReport(positions))
    println("perdedores: ${losers(positions)}")
    println(positionsJson(positions))
}
