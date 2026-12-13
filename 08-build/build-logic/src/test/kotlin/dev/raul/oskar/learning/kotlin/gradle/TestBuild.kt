package dev.raul.oskar.learning.kotlin.gradle

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import java.io.File
import java.nio.file.Files

/**
 * Un build de Gradle de verdad en un directorio temporal, con los plugins de build-logic en su classpath
 * (`withPluginClasspath`: los metadatos que genera `kotlin-dsl`/`java-gradle-plugin`) y el catálogo de 08-build.
 */
class TestBuild(name: String) {
    val dir: File = Files.createTempDirectory("tk-$name").toFile()

    init {
        // El catálogo de 08-build copiado a gradle/libs.versions.toml: Gradle lo toma solo, sin declararlo.
        File(System.getProperty("catalog")).copyTo(dir.resolve("gradle/libs.versions.toml"))
        write(
            "settings.gradle.kts",
            """
            pluginManagement {
                repositories {
                    gradlePluginPortal()
                    mavenCentral()
                }
            }
            dependencyResolutionManagement {
                repositories {
                    mavenCentral()
                }
            }
            rootProject.name = "$name"
            """.trimIndent(),
        )
        // Con su .editorconfig: ktlint revisa también los scripts .gradle.kts de cada build (ktlintKotlinScriptCheck).
        write(".editorconfig", "root = true\n[*.{kt,kts}]\nmax_line_length = 120\nktlint_code_style = intellij_idea\n")
    }

    fun write(path: String, content: String): TestBuild = apply {
        dir.resolve(path).apply { parentFile.mkdirs() }.writeText(content.trimIndent() + "\n")
    }

    private fun runner(vararg args: String): GradleRunner =
        GradleRunner.create().withProjectDir(dir).withPluginClasspath().withArguments(*args, "--stacktrace")

    fun build(vararg args: String): BuildResult = runner(*args).build()

    fun fail(vararg args: String): BuildResult = runner(*args).buildAndFail()
}
