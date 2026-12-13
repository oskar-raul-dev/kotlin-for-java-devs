package dev.raul.oskar.learning.kotlin.idioms

import java.nio.file.Files
import java.nio.file.Path

/**
 * Una revisión automática mínima, para medir (no para reemplazar al revisor): cuenta en un archivo Kotlin lo que un
 * equipo Kotlin marca en un PR. Sirve para el caso de la lección y para el ⚡ ("cero `!!` y menos `var` medidos").
 * Es texto, no un analizador de verdad: ignora los comentarios de línea y de bloque y el contenido de las cadenas.
 */
enum class Smell(val pattern: Regex, val advice: String) {
    BANG_BANG(Regex("""!!"""), "decide si puede ser null: `?.`, `?:`, `requireNotNull` o un tipo no nulo"),
    VAR(Regex("""\bvar\s"""), "`val` salvo que el valor cambie de verdad"),
    OPTIONAL(Regex("""\bOptional<"""), "`T?` en vez de `Optional<T>`"),
    EXPOSED_MUTABLE(Regex("""^\s*(?:public\s+|internal\s+)?va[lr]\s+\w+\s*:\s*Mutable(?:List|Map|Set)<""", RegexOption.MULTILINE), "exponer `List`/`Map` de solo lectura (o una copia)"),
    DATA_CLASS_ENTITY(Regex("""@Entity\s+(?:\w+\s+)*data\s+class"""), "una entidad JPA no es `data class` (equals/hashCode con id mutable, proxies)"),
    JAVA_UTILS(Regex("""\bobject\s+\w+Utils\b"""), "funciones de nivel superior o de extensión"),
}

data class ReviewReport(val counts: Map<Smell, Int>) {
    operator fun get(smell: Smell): Int = counts[smell] ?: 0
    val total: Int get() = counts.values.sum()
}

/** Quita comentarios y el contenido de las cadenas, para no contar `!!` dentro de un KDoc o de un mensaje. */
internal fun stripCommentsAndStrings(source: String): String = source
    .replace(Regex("""/\*.*?\*/""", RegexOption.DOT_MATCHES_ALL), "")
    .replace(Regex("""\"\"\".*?\"\"\"""", RegexOption.DOT_MATCHES_ALL), "\"\"")
    .replace(Regex(""""(?:\\.|[^"\\])*""""), "\"\"")
    .replace(Regex("""//[^\n]*"""), "")

fun review(source: String): ReviewReport {
    val code = stripCommentsAndStrings(source)
    return ReviewReport(Smell.entries.associateWith { it.pattern.findAll(code).count() })
}

fun review(file: Path): ReviewReport = review(Files.readString(file))
