package dev.raul.oskar.learning.kotlin.architecture

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.readLines

/**
 * La regla de dependencias de la arquitectura hexagonal, comprobable: el dominio no importa infraestructura ni capas de
 * afuera. Lee los `import` de los fuentes (en un proyecto real se usa ArchUnit o Konsist, o módulos de Gradle que ni
 * siquiera tienen esas librerías en el classpath, que es lo que pide el ⚡).
 */
val forbiddenInDomain = listOf(
    "java.sql.", "javax.sql.", "jakarta.", "javax.persistence.", "org.springframework.", "org.hibernate.",
    "dev.raul.oskar.learning.kotlin.architecture.adapters", "dev.raul.oskar.learning.kotlin.architecture.application",
)

/** Las líneas `import` que rompen la regla, por archivo. */
fun violations(sources: Map<String, List<String>>, forbidden: List<String> = forbiddenInDomain): Map<String, List<String>> =
    sources.mapValues { (_, lines) ->
        lines.map { it.trim() }.filter { line -> line.startsWith("import ") && forbidden.any { line.removePrefix("import ").startsWith(it) } }
    }.filterValues { it.isNotEmpty() }

/** Los fuentes Kotlin bajo un directorio, como nombre → líneas. */
fun kotlinSources(dir: Path): Map<String, List<String>> =
    Files.walk(dir).use { paths -> paths.filter { it.extension == "kt" }.toList() }.associate { dir.relativize(it).toString() to it.readLines() }
