package dev.raul.oskar.learning.kotlin.gradle

import org.gradle.testkit.runner.TaskOutcome
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

/** Los plugins de convención y las trampas del temario, en builds reales con Gradle TestKit. */
class ConventionPluginsTest {

    private fun kotlinModule(name: String) = TestBuild(name)
        .write("build.gradle.kts", """plugins { id("learning.kotlin-jvm") }""")
        .write(
            "src/main/kotlin/demo/Money.kt",
            """
            package demo

            fun cents(amount: String): Long = amount.toBigDecimal().movePointRight(2).longValueExact()
            """,
        )
        .write(
            "src/test/kotlin/demo/MoneyTest.kt",
            """
            package demo

            import kotlin.test.Test
            import kotlin.test.assertEquals

            class MoneyTest {
                @Test
                fun `cents are exact`() = assertEquals(1050L, cents("10.50"))
            }
            """,
        )

    @Test
    fun `one plugin id replaces the Kotlin, toolchain and JUnit blocks`() {
        val result = kotlinModule("convention").build("test")
        assertEquals(TaskOutcome.SUCCESS, result.task(":test")?.outcome)
    }

    @Test
    fun `build-info generates a source that the module compiles against`() {
        val build = TestBuild("buildinfo")
            .write("build.gradle.kts", """plugins { id("learning.kotlin-jvm"); id("learning.build-info") }""")
            .write(
                "src/main/kotlin/demo/Show.kt",
                """
                package demo

                import dev.raul.oskar.learning.kotlin.buildinfo.BuildInfo

                fun kotlinOfProject(): String = BuildInfo.projectKotlin
                """,
            )
        val result = build.build("compileKotlin")
        assertEquals(TaskOutcome.SUCCESS, result.task(":generateBuildInfo")?.outcome)
        val generated = build.dir.resolve("build/generated/buildinfo/dev/raul/oskar/learning/kotlin/buildinfo/BuildInfo.kt")
        assertContains(generated.readText(), "const val projectKotlin: String = \"2.4.21\"")
    }

    @Test
    fun `the configuration cache is reused when nothing changed`() {
        val build = kotlinModule("cache")
        assertContains(build.build("help", "--configuration-cache").output, "Configuration cache entry stored")
        assertContains(build.build("help", "--configuration-cache").output, "Reusing configuration cache")
    }

    @Test
    fun `reading project at execution time breaks the configuration cache`() {
        val build = TestBuild("breaks-cache").write(
            "build.gradle.kts",
            """
            tasks.register("whoAmI") {
                doLast { println(project.name) }
            }
            """,
        )
        assertContains(build.build("whoAmI").output, "breaks-cache")
        val result = build.fail("whoAmI", "--configuration-cache")
        assertContains(result.output, "invocation of 'Task.project' at execution time is unsupported")
    }

    @Test
    fun `apply(plugin) gives no typed accessors`() {
        val build = TestBuild("no-accessors").write(
            "build.gradle.kts",
            """
            apply(plugin = "application")
            application { mainClass.set("demo.MainKt") }
            """,
        )
        // `application { }` no existe como accesor del proyecto: el compilador del script cae en el de `plugins { }`
        // y no encuentra `mainClass` (medido en Gradle 9.9.1).
        assertContains(build.fail("help").output, "Unresolved reference 'mainClass'")
        build.write(
            "build.gradle.kts",
            """
            plugins { application }
            application { mainClass.set("demo.MainKt") }
            """,
        )
        build.build("help")
    }

    @Test
    fun `catalog aliases with dashes are used with dots`() {
        val build = TestBuild("catalog").write(
            "build.gradle.kts",
            """
            println("module=" + libs.kotlinx.serialization.json.get().module)
            println("kotlin=" + libs.versions.kotlin.get())
            """,
        )
        val output = build.build("help").output
        assertContains(output, "module=org.jetbrains.kotlinx:kotlinx-serialization-json")
        assertContains(output, "kotlin=2.4.21")
    }
}
