@file:OptIn(ExperimentalCompilerApi::class)

package dev.raul.oskar.learning.kotlin.ksp.processor

import com.tschuchort.compiletesting.JvmCompilationResult
import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.configureKsp
import com.tschuchort.compiletesting.kspSourcesDir
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * El procesador probado sin Gradle: kotlin-compile-testing corre KSP2 y luego kotlinc en memoria, sobre fuentes
 * escritos en la prueba. Así se prueba tanto lo que genera (que compile y funcione) como sus errores (texto y símbolo).
 */
class BuilderProcessorTest {

    private val annotation = SourceFile.kotlin(
        "GenerateBuilder.kt",
        """
        package dev.raul.oskar.learning.kotlin.ksp

        @Target(AnnotationTarget.CLASS)
        annotation class GenerateBuilder
        """.trimIndent(),
    )

    private fun compile(vararg sources: SourceFile): Pair<KotlinCompilation, JvmCompilationResult> {
        val compilation = KotlinCompilation().apply {
            this.sources = listOf(annotation, *sources)
            inheritClassPath = true
            messageOutputStream = ByteArrayOutputStream()
            configureKsp {
                symbolProcessorProviders += BuilderProcessorProvider()
                withCompilation = true      // después de generar, compila también lo generado
            }
        }
        return compilation to compilation.compile()
    }

    @Test
    fun `the generated builder compiles and works`() {
        val (_, result) = compile(
            SourceFile.kotlin(
                "Bank.kt",
                """
                package bank
                import dev.raul.oskar.learning.kotlin.ksp.GenerateBuilder

                @GenerateBuilder
                data class Transfer(val from: String, val to: String, val amountCents: Long, val memo: String?)

                fun demo(): Transfer = buildTransfer { from = "A"; to = "B"; amountCents = 5 }
                """.trimIndent(),
            ),
        )
        assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode, result.messages)
        val demo = result.classLoader.loadClass("bank.BankKt").getMethod("demo").invoke(null)
        assertEquals("Transfer(from=A, to=B, amountCents=5, memo=null)", demo.toString())
    }

    @Test
    fun `one file per class plus the aggregated registry`() {
        val (compilation, result) = compile(
            SourceFile.kotlin("A.kt", "package m\nimport dev.raul.oskar.learning.kotlin.ksp.GenerateBuilder\n@GenerateBuilder class Tick(val symbol: String)"),
            SourceFile.kotlin("B.kt", "package m\nimport dev.raul.oskar.learning.kotlin.ksp.GenerateBuilder\n@GenerateBuilder class Candle(val open: Long)"),
        )
        assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode, result.messages)
        val generated = compilation.kspSourcesDir.walk().filter { it.isFile }.map { it.name }.toSortedSet()
        assertEquals(sortedSetOf("CandleBuilder.kt", "GeneratedBuilders.kt", "TickBuilder.kt"), generated)
    }

    @Test
    fun `a private constructor is a compile error that points at the class`() {
        val (_, result) = compile(
            SourceFile.kotlin(
                "Ledger.kt",
                """
                package bank
                import dev.raul.oskar.learning.kotlin.ksp.GenerateBuilder

                @GenerateBuilder
                class AccountId private constructor(val value: String)
                """.trimIndent(),
            ),
        )
        assertEquals(KotlinCompilation.ExitCode.COMPILATION_ERROR, result.exitCode)
        val error = result.messages.lines().single { it.startsWith("e: [ksp]") }
        // Línea 5: la de `class AccountId` (medido: KSP ubica la declaración, no la línea de su anotación).
        assertTrue("Ledger.kt:5" in error, error)
        assertTrue("constructor primario no privado en AccountId" in error, error)
    }

    @Test
    fun `an interface is rejected with its own message`() {
        val (_, result) = compile(
            SourceFile.kotlin(
                "Market.kt",
                "package market\nimport dev.raul.oskar.learning.kotlin.ksp.GenerateBuilder\n@GenerateBuilder\ninterface PriceFeed",
            ),
        )
        assertEquals(KotlinCompilation.ExitCode.COMPILATION_ERROR, result.exitCode)
        assertTrue(result.messages.contains("solo se aplica a clases"), result.messages)
    }

    @Test
    fun `without annotated classes nothing is generated`() {
        val (compilation, result) = compile(SourceFile.kotlin("Plain.kt", "package p\nclass Plain(val x: Int)"))
        assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode)
        assertEquals(0, compilation.kspSourcesDir.walk().count { it.isFile })
    }
}
