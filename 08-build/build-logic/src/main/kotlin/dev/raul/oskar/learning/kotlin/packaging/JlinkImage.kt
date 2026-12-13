package dev.raul.oskar.learning.kotlin.packaging

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Nested
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import org.gradle.jvm.toolchain.JavaLauncher
import org.gradle.process.ExecOperations
import javax.inject.Inject

/**
 * Un runtime recortado con `jlink` (solo los módulos de `modules`) y la aplicación al lado, en el classpath:
 *
 * ```
 * image/runtime/bin/java     el JRE propio
 * image/app/                los jars: la app, la stdlib de Kotlin y sus dependencias
 * image/bin/<launcher>       el script que arranca todo
 * ```
 *
 * La app no se pasa a jlink: jlink solo acepta módulos con `module-info`, y la stdlib de Kotlin y casi todas las
 * librerías son módulos automáticos. Por eso jlink arma el JRE y los jars van por classpath.
 */
abstract class JlinkImage @Inject constructor(private val exec: ExecOperations) : DefaultTask() {
    /** El JDK del toolchain: su `bin/jlink` y sus `jmods`. */
    @get:Nested
    abstract val launcher: Property<JavaLauncher>

    @get:Input
    abstract val modules: ListProperty<String>

    @get:Classpath
    abstract val classpath: ConfigurableFileCollection

    @get:Input
    abstract val mainClass: Property<String>

    @get:Input
    abstract val launcherName: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun link() {
        val out = outputDirectory.get().asFile.apply { deleteRecursively() }
        val jdk = launcher.get().metadata.installationPath.asFile
        exec.exec {
            commandLine(
                jdk.resolve("bin/jlink").absolutePath,
                "--add-modules", modules.get().joinToString(","),
                "--strip-debug", "--no-header-files", "--no-man-pages", "--compress", "zip-6",
                "--output", out.resolve("runtime").absolutePath,
            )
        }
        val app = out.resolve("app").apply { mkdirs() }
        classpath.files.filter { it.isFile }.forEach { it.copyTo(app.resolve(it.name)) }
        val script = out.resolve("bin/${launcherName.get()}")
        script.parentFile.mkdirs()
        script.writeText(
            """
            |#!/bin/sh
            |# Arranca la app con el runtime de jlink que está al lado (no usa el Java instalado).
            |HERE="${'$'}(cd "${'$'}(dirname "${'$'}0")/.." && pwd)"
            |exec "${'$'}HERE/runtime/bin/java" -cp "${'$'}HERE/app/*" ${mainClass.get()} "${'$'}@"
            |""".trimMargin(),
        )
        script.setExecutable(true)
    }
}

/** Corre un ejecutable y comprueba que su salida contiene lo esperado (la verificación del binario nativo). */
abstract class VerifyCli @Inject constructor(private val exec: ExecOperations) : DefaultTask() {
    @get:org.gradle.api.tasks.InputFile
    abstract val binary: org.gradle.api.file.RegularFileProperty

    @get:Input
    abstract val arguments: ListProperty<String>

    @get:Input
    abstract val expected: ListProperty<String>

    @TaskAction
    fun verify() {
        val output = java.io.ByteArrayOutputStream()
        val started = System.nanoTime()
        exec.exec {
            commandLine(listOf(binary.get().asFile.absolutePath) + arguments.get())
            standardOutput = output
        }
        val millis = (System.nanoTime() - started) / 1_000_000
        val text = output.toString(Charsets.UTF_8)
        val missing = expected.get().filterNot { it in text }
        check(missing.isEmpty()) { "La salida no tiene $missing:\n$text" }
        logger.lifecycle(
            "OK ${binary.get().asFile.name}: ${binary.get().asFile.length() / 1024} KiB, ${millis} ms (con el arranque del proceso)",
        )
    }
}
