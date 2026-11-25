package dev.raul.oskar.learning.kotlin.dsl

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.exceptions.UnbalancedEntry
import dev.raul.oskar.learning.kotlin.oop.Position
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DslTest {
    private val day = LocalDate.of(2026, 3, 2)

    @Test
    fun `journalEntry builds a balanced entry`() {
        val entry = journalEntry(day) {
            memo = "comisión"
            debit("EXP-FEES", "12.50")
            credit("ACC-1", "12.50")
        }
        assertEquals("comisión", entry.memo)
        assertEquals(listOf("EXP-FEES", "ACC-1"), entry.lines.map { it.account })
        assertEquals(Money.of("12.50"), entry.total)
    }

    @Test
    fun `an unbalanced entry fails when the block ends`() {
        val e = assertFailsWith<UnbalancedEntry> {
            journalEntry(day) { debit("ACC-1", "10.00"); credit("ACC-2", "9.99") }
        }
        assertEquals("asiento desbalanceado: débitos 10.00 USD, créditos 9.99 USD", e.message)
        assertFailsWith<IllegalArgumentException> { journalEntry(day) { } }   // sin líneas
    }

    @Test
    fun `a builder that escapes the block cannot change the entry`() {
        lateinit var escaped: JournalEntryBuilder
        val entry = journalEntry(day) {
            escaped = this
            debit("CASH", "1.00")
            credit("ACC-1", "1.00")
        }
        assertFailsWith<IllegalStateException> { escaped.debit("CASH", "999.00") }
        assertEquals(2, entry.lines.size)                       // el valor construido es una copia
    }

    @Test
    fun `journal builds several entries`() {
        val entries = journal {
            entry(day) { memo = "depósito"; debit("CASH", "100.00"); credit("ACC-1", "100.00") }
            entry(day.plusDays(1)) { memo = "retiro"; debit("ACC-1", "40.00"); credit("CASH", "40.00") }
            // entry(day) { entry(day) { } }   // no compila con @LedgerDsl: "'fun entry(…)' cannot be called in this
            //                                 // context with an implicit receiver" (medido). Sin la marca, compila.
        }
        assertEquals(listOf("depósito", "retiro"), entries.map { it.memo })
        assertFailsWith<UnbalancedEntry> { journal { entry(day) { debit("CASH", "1.00"); credit("ACC-1", "2.00") } } }
    }

    @Test
    fun `context parameters reach post without passing them`() {
        val log = AuditLog()
        val entry = journalEntry(day) { memo = "depósito"; debit("CASH", "5.00"); credit("ACC-1", "5.00") }
        val posted = inTransaction("TX-1", log) {
            post(entry)
            post(entry.copy(memo = "otro"))
            2
        }
        assertEquals(2, posted)
        assertEquals(listOf("TX-1: depósito por 5.00 USD", "TX-1: otro por 5.00 USD", "TX-1: commit de 2 asientos"), log.lines)
        // post(entry) aquí afuera no compila: "no context argument for 'tx: Transaction' found" (medido).
    }

    @Test
    fun `an implicit receiver also fills a context parameter`() {
        val tx = Transaction("TX-2")
        val log = AuditLog()
        val entry = journalEntry(day) { debit("CASH", "1.00"); credit("ACC-1", "1.00") }
        with(tx) { with(log) { post(entry) } }
        assertEquals(1, tx.posted.size)
        tx.commit()
        assertFailsWith<IllegalStateException> { with(tx) { with(log) { post(entry) } } }
    }

    private val positions = listOf(
        Position("ACME", 10, Money.of("100.00")).apply { lastPrice = Money.of("112.40") },
        Position("ORBX", 5, Money.of("50.00")).apply { lastPrice = Money.of("47.00") },
        Position("LUMA", 3, Money.of("20.00")),
    )

    @Test
    fun `buildString and buildList return finished values`() {
        val report = portfolioReport(positions)
        assertEquals(5, report.lines().size)                    // encabezado, tres posiciones, total
        assertTrue(report.lines()[1].startsWith("ACME"))
        assertEquals("TOTAL P&L 109.00 USD", report.lines().last())
        assertEquals(listOf("ORBX"), losers(positions))
    }

    @Test
    fun `a multi-dollar template leaves a lone dollar as text`() {
        val json = positionsJson(positions.take(1))
        assertEquals("[\n  {\"\$type\": \"position\", \"ticker\": \"ACME\", \"quantity\": 10}\n]", json)
    }
}
