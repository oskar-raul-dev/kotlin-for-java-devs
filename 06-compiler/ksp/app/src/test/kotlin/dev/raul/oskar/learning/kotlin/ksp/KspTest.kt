package dev.raul.oskar.learning.kotlin.ksp

import java.io.File
import java.time.Instant
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** El código que generó KSP se usa como cualquier otro: compila con el módulo y se prueba aquí. */
class KspTest {

    @Test
    fun `the generated dsl builds the class`() {
        val transfer = buildTransfer {
            from = "ACC-00001234-82"; to = "ACC-00005678-39"; amountCents = 1_000; memo = "Alquiler"
        }
        assertEquals(Transfer("ACC-00001234-82", "ACC-00005678-39", 1_000, "Alquiler"), transfer)
    }

    @Test
    fun `a nullable parameter nobody set travels as null`() {
        val transfer = buildTransfer { from = "A"; to = "B"; amountCents = 1 }
        assertNull(transfer.memo)
    }

    @Test
    fun `a missing required parameter fails when building, naming the parameter`() {
        val error = assertFailsWith<IllegalStateException> { buildJournalEntry { id = 7; description = "Apertura" } }
        assertEquals("falta 'bookedOn' para construir JournalEntry", error.message)
    }

    @Test
    fun `the builder class can be used directly too`() {
        val at = Instant.parse("2026-10-07T14:30:00Z")
        val tick = TickBuilder().apply { symbol = "KTLN"; priceCents = 18_234; volume = 300; this.at = at }.build()
        assertEquals(Tick("KTLN", 18_234, 300, at), tick)
        assertEquals(JournalEntry(1, "Apertura", LocalDate.of(2026, 10, 7)),
            buildJournalEntry { id = 1; description = "Apertura"; bookedOn = LocalDate.of(2026, 10, 7) })
    }

    @Test
    fun `the aggregating registry lists every annotated class`() {
        assertEquals(
            listOf("Transfer", "Tick", "JournalEntry").map { "dev.raul.oskar.learning.kotlin.ksp.$it" }.sorted(),
            GeneratedBuilders.names.sorted(),
        )
    }

    @Test
    fun `generated sources live under build, one file per class plus the registry`() {
        // Gradle corre las pruebas con el directorio del subproyecto como directorio de trabajo.
        val dir = File("build/generated/ksp/main/kotlin/dev/raul/oskar/learning/kotlin/ksp")
        val files = dir.listFiles()!!.map { it.name }.sorted()
        assertEquals(listOf("GeneratedBuilders.kt", "JournalEntryBuilder.kt", "TickBuilder.kt", "TransferBuilder.kt"), files)
        assertTrue(File(dir, "TransferBuilder.kt").readText().contains("No editar"))
    }
}
