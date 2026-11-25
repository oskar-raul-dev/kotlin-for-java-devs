package dev.raul.oskar.learning.kotlin.dsl

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.exceptions.UnbalancedEntry
import java.time.LocalDate

/**
 * Marca los builders del DSL del libro diario. Dentro de un bloque marcado, el receptor implícito del bloque de
 * AFUERA deja de verse: en `journal { entry(d) { entry(d) { } } }` el `entry` interno no compila ("cannot be called
 * in this context with an implicit receiver", medido). Sin la marca compilaría y agregaría un asiento al diario.
 */
@DslMarker
annotation class LedgerDsl

data class JournalLine(val account: String, val debit: Money, val credit: Money)

/** El resultado es inmutable: `lines` es una copia, el builder no sale del bloque. */
data class JournalEntry(val date: LocalDate, val memo: String, val lines: List<JournalLine>) {
    val total: Money get() = lines.fold(Money.zero()) { acc, line -> acc + line.debit }
}

/**
 * El builder del asiento. Las funciones del DSL son funciones normales; lo que lo vuelve un DSL es que el bloque es una
 * lambda con receptor (`JournalEntryBuilder.() -> Unit`), así que adentro `debit(...)` es `this.debit(...)`.
 */
@LedgerDsl
class JournalEntryBuilder internal constructor(private val date: LocalDate) {
    var memo: String = ""
    private val lines = mutableListOf<JournalLine>()
    private var built = false

    fun debit(account: String, amount: String) = add(JournalLine(account, Money.of(amount), Money.zero()))

    fun credit(account: String, amount: String) = add(JournalLine(account, Money.zero(), Money.of(amount)))

    private fun add(line: JournalLine) {
        check(!built) { "el asiento ya se construyó: no se le pueden agregar líneas" }   // el builder que escapó
        lines += line
    }

    /** Valida al terminar el bloque: un asiento desbalanceado no llega a existir. */
    internal fun build(): JournalEntry {
        built = true
        require(lines.size >= 2) { "un asiento necesita al menos dos líneas" }
        val debits = lines.fold(Money.zero()) { acc, l -> acc + l.debit }
        val credits = lines.fold(Money.zero()) { acc, l -> acc + l.credit }
        if (debits != credits) throw UnbalancedEntry(debits, credits)
        return JournalEntry(date, memo, lines.toList())
    }
}

fun journalEntry(date: LocalDate, block: JournalEntryBuilder.() -> Unit): JournalEntry =
    JournalEntryBuilder(date).apply(block).build()

@LedgerDsl
class JournalBuilder internal constructor() {
    private val entries = mutableListOf<JournalEntry>()

    fun entry(date: LocalDate, block: JournalEntryBuilder.() -> Unit) {
        entries += journalEntry(date, block)
    }

    internal fun build(): List<JournalEntry> = entries.toList()
}

/** Varios asientos; si uno está desbalanceado, el diario entero falla. */
fun journal(block: JournalBuilder.() -> Unit): List<JournalEntry> = JournalBuilder().apply(block).build()
