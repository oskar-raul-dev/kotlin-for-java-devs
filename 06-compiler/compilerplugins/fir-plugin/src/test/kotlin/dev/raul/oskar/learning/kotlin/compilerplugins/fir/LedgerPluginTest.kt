@file:OptIn(ExperimentalCompilerApi::class)

package dev.raul.oskar.learning.kotlin.compilerplugins.fir

import com.tschuchort.compiletesting.JvmCompilationResult
import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.SourceFile
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * El plugin probado como se prueba un compilador: se compila código en memoria (kotlin-compile-testing) con el plugin
 * registrado y se miran los mensajes. Cada mensaje trae archivo, línea y columna: `w: file:///…/Ledger.kt:6:1 …`.
 */
class LedgerPluginTest {

    // Una copia mínima de la anotación de JPA: el checker la reconoce por su ClassId, no hace falta la librería.
    private val jakarta = SourceFile.kotlin("Entity.kt", "package jakarta.persistence\n\nannotation class Entity\n")

    private fun compile(source: String, withPlugin: Boolean = true): JvmCompilationResult = KotlinCompilation().apply {
        sources = listOf(jakarta, SourceFile.kotlin("Ledger.kt", source))
        if (withPlugin) compilerPluginRegistrars = listOf(LedgerPluginRegistrar())
        messageOutputStream = ByteArrayOutputStream()   // sin esto, cada compilación imprime en la consola
    }.compile()

    private fun JvmCompilationResult.warnings(): List<String> =
        messages.lines().filter { it.startsWith("w:") && "entidad JPA" in it }

    @Test
    fun `an entity declared as data class gets the warning at the data modifier`() {
        val result = compile(
            """
            package bank

            import jakarta.persistence.Entity

            @Entity
            data class AccountEntity(val id: String, val balanceCents: Long)
            """.trimIndent(),
        )
        assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode)    // un aviso no rompe la compilación
        val warning = result.warnings().single()
        // Línea 6, columna 1: donde empieza el modificador `data` (SourceElementPositioningStrategies.DATA_MODIFIER).
        assertTrue(warning.contains("Ledger.kt:6:1"), warning)
        assertTrue(warning.contains("no debería ser 'data class'"), warning)
    }

    @Test
    fun `a plain data class or a regular entity is fine`() {
        val result = compile(
            """
            package bank

            import jakarta.persistence.Entity

            data class TransferRequest(val from: String, val to: String, val cents: Long)

            @Entity
            class JournalEntryEntity(val id: Long)
            """.trimIndent(),
        )
        assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode)
        assertEquals(emptyList(), result.warnings())
    }

    @Test
    fun `the annotation is matched by its resolved symbol, not by its text`() {
        val result = compile(
            """
            package bank

            import jakarta.persistence.Entity as Table

            @Table
            data class PostingEntity(val id: Long)

            @jakarta.persistence.Entity
            data class FxRateEntity(val currency: String)
            """.trimIndent(),
        )
        assertEquals(2, result.warnings().size, result.messages)
    }

    @Test
    fun `without the plugin the same code compiles silently`() {
        val result = compile(
            """
            package bank

            @jakarta.persistence.Entity
            data class AccountEntity(val id: String)
            """.trimIndent(),
            withPlugin = false,
        )
        assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode)
        assertEquals(emptyList(), result.warnings())
    }

    @Test
    fun `the diagnostic can be suppressed by its name like any compiler warning`() {
        val result = compile(
            """
            package bank

            @Suppress("JPA_ENTITY_AS_DATA_CLASS")
            @jakarta.persistence.Entity
            data class AccountEntity(val id: String)
            """.trimIndent(),
        )
        assertFalse(result.messages.contains("entidad JPA"), result.messages)
    }
}
