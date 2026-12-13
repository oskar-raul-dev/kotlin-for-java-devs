package dev.raul.oskar.learning.kotlin.quality

import dev.raul.oskar.learning.kotlin.gradle.TestBuild
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertTrue

/**
 * `learning.quality` en builds reales: cada puerta (detekt, ktlint, Kover) falla con su mensaje ante un error sembrado,
 * y la baseline esconde lo viejo. Los proyectos se escriben en cada prueba (no hay fixtures en el código del curso).
 */
class QualityGatesTest {

    private fun module(name: String, main: String, test: String? = null) = TestBuild(name)
        .write(
            "build.gradle.kts",
            """
            plugins {
                id("learning.kotlin-jvm")
                id("learning.quality")
            }
            """,
        )
        .write("src/main/kotlin/demo/Code.kt", main)
        .apply { if (test != null) write("src/test/kotlin/demo/CodeTest.kt", test) }

    private val covered = """
        package demo

        import kotlin.test.Test
        import kotlin.test.assertEquals

        class CodeTest {
            @Test
            fun `fee is a tenth`() = assertEquals(10, fee(100))
        }
    """

    @Test
    fun `clean and tested code passes check`() {
        module(
            "clean",
            """
            package demo

            private const val FEE_DIVISOR = 10

            fun fee(amount: Int): Int = amount / FEE_DIVISOR
            """,
            covered,
        ).build("check")
    }

    @Test
    fun `the double bang is caught only by detekt with type resolution`() {
        val build = module(
            "bang",
            """
            package demo

            fun length(text: String?): Int = text!!.length
            """,
        )
        build.build("detekt")
        val result = build.fail("detektMain")
        assertContains(result.output, "UnsafeCallOnNullableType")
    }

    @Test
    fun `a badly formatted file fails ktlint`() {
        val result = module(
            "format",
            """
            package demo
            fun  fee( amount :Int ):Int=amount/10
            """,
        ).fail("ktlintCheck")
        assertContains(result.output, "KtLint found code style violations")
    }

    @Test
    fun `a function without tests fails the coverage rule`() {
        val result = module(
            "coverage",
            """
            package demo

            private const val FEE_DIVISOR = 10
            private const val PENALTY = 25

            fun fee(amount: Int): Int = amount / FEE_DIVISOR

            fun penalty(days: Int): Int = if (days > 0) days * PENALTY else 0

            fun waive(days: Int): Int = if (days > 2) penalty(days) / 2 else 0
            """,
            covered,
        ).fail("koverVerify")
        assertContains(result.output, "Rule violated")
    }

    @Test
    fun `a baseline hides the old issue`() {
        val build = module(
            "baseline",
            """
            package demo

            fun yearlyFee(monthly: Int): Int = monthly * 12
            """,
        )
        assertContains(build.fail("detekt").output, "MagicNumber")
        build.build("detektBaseline")
        assertTrue(build.dir.resolve("detekt-baseline.xml").readText().contains("MagicNumber"))
        build.build("detekt")
    }
}
