package dev.raul.oskar.learning.kotlin.gradle

import java.io.File

/** `./gradlew -p 08-build :gradle:run --console=plain` (directorio de trabajo: 08-build/gradle). */
fun main() {
    println("Kotlin del proyecto (plugin kotlin(\"jvm\")): ${BuildInfo.projectKotlin}")
    println("Kotlin embebido en Gradle ${BuildInfo.gradleVersion}: ${BuildInfo.gradleEmbeddedKotlin}")
    println("Kotlin de la stdlib en el classpath, al correr: ${KotlinVersion.CURRENT}")
    println("Versión del módulo: ${BuildInfo.moduleVersion}")

    val catalog = parseCatalog(File("../gradle/libs.versions.toml").readText())
    println()
    println("Catálogo de 08-build: ${catalog.versions.size} versiones, ${catalog.libraries.size} librerías")
    for (library in catalog.libraries) {
        val version = catalog.versionOf(library.alias) ?: "del BOM"
        println("  ${accessorFor(library.alias).padEnd(PAD)} ${library.module} ($version)")
    }
    catalog.plugins.keys.forEach { println("  ${accessorFor(it, plugin = true)}") }
}

private const val PAD = 40
