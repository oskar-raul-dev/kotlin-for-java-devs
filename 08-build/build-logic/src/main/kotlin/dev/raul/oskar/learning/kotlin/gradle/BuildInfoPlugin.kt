package dev.raul.oskar.learning.kotlin.gradle

import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.embeddedKotlinVersion
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.plugin.getKotlinPluginVersion

/** Lo que el módulo configura: el paquete del objeto generado. */
interface BuildInfoExtension {
    val packageName: Property<String>
}

/**
 * Genera `BuildInfo.kt` con datos del build (versiones de Kotlin del proyecto y de Gradle, versión del módulo). Muestra
 * la API perezosa de Gradle: nada se calcula al configurar; las propiedades (`Property`, `MapProperty`) se conectan con
 * proveedores y se leen recién en la acción de la tarea. Así la tarea es cacheable y compatible con la configuration cache.
 */
@CacheableTask
abstract class GenerateBuildInfo : DefaultTask() {
    @get:Input
    abstract val packageName: Property<String>

    @get:Input
    abstract val values: MapProperty<String, String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val pkg = packageName.get()
        val dir = outputDirectory.get().asFile.resolve(pkg.replace('.', '/')).apply { mkdirs() }
        val constants = values.get().toSortedMap().entries.joinToString("\n") { (key, value) ->
            "    const val $key: String = \"${value.replace("\"", "\\\"")}\""
        }
        dir.resolve("BuildInfo.kt").writeText(
            """
            |// Generado por la tarea generateBuildInfo (build-logic, plugin learning.build-info). No editar.
            |package $pkg
            |
            |object BuildInfo {
            |$constants
            |}
            |""".trimMargin(),
        )
    }
}

/** `id("learning.build-info")`: registra la tarea y agrega su salida a las fuentes de Kotlin (la dependencia se infiere). */
class BuildInfoPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.create<BuildInfoExtension>("buildInfo")
        extension.packageName.convention(project.provider { "${project.group}.${project.name}".replace('-', '_') })

        val task = project.tasks.register<GenerateBuildInfo>("generateBuildInfo") {
            group = "build"
            description = "Genera BuildInfo.kt con las versiones del build"
            packageName.set(extension.packageName)
            // getKotlinPluginVersion: el Kotlin del proyecto (el del plugin kotlin("jvm")). embeddedKotlinVersion: el que
            // Gradle trae para sus scripts, el que muestra `./gradlew --version`. Pueden no coincidir.
            values.put("projectKotlin", project.getKotlinPluginVersion())
            values.put("gradleEmbeddedKotlin", embeddedKotlinVersion)
            values.put("gradleVersion", project.gradle.gradleVersion)
            values.put("moduleVersion", project.provider { project.version.toString() })
            outputDirectory.set(project.layout.buildDirectory.dir("generated/buildinfo"))
        }

        project.plugins.withId("org.jetbrains.kotlin.jvm") {
            project.extensions.getByType(KotlinJvmProjectExtension::class.java)
                .sourceSets.getByName("main").kotlin.srcDir(task.flatMap { it.outputDirectory })
        }
    }
}
