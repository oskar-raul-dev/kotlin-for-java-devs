package dev.raul.oskar.learning.kotlin.docs

import dev.raul.oskar.learning.kotlin.gradle.TestBuild
import kotlin.test.Test
import kotlin.test.assertContains

/** `learning.docs` con failOnWarning: un @sample que no resuelve corta la generación en vez de desaparecer en silencio. */
class DocsPluginTest {
    private fun module(sample: String) = TestBuild("docs")
        .write(
            "build.gradle.kts",
            """
            plugins {
                id("learning.kotlin-jvm")
                id("learning.docs")
            }
            """,
        )
        .write(
            "src/main/kotlin/demo/Fees.kt",
            """
            package demo

            /**
             * La comisión de un monto en centavos.
             *
             * @sample $sample
             */
            fun fee(cents: Long): Long = cents / 100
            """,
        )
        .write(
            "src/samples/kotlin/demo/FeeSamples.kt",
            """
            package demo

            fun feeOfTenDollars(): Long = fee(1000)
            """,
        )

    @Test
    fun `a resolved sample generates the site`() {
        val build = module("demo.feeOfTenDollars")
        build.build("dokkaGenerate")
        val page = build.dir.walkTopDown().first { it.name == "fee.html" }.readText()
        assertContains(page, "fee(1000)")
    }

    @Test
    fun `an unresolved sample fails the generation`() {
        val result = module("demo.doesNotExist").fail("dokkaGenerate")
        result.output.lines().filter { "doesNotExist" in it || "warningCount" in it }.forEach(::println)
        assertContains(result.output, "demo.doesNotExist")
        assertContains(result.output, "Failed with warningCount=1")
    }
}
