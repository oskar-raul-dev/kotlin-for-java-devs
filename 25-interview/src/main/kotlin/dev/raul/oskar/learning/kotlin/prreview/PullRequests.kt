package dev.raul.oskar.learning.kotlin.prreview

// El material de la lección: PRs como diffs unificados en src/main/resources/prreview/ (con errores sembrados), y lo
// mínimo para leerlos y comentarlos como en una revisión real.

/** Un PR leído de su diff: título, archivos tocados y las líneas agregadas (sin el `+`). */
data class PullRequest(val name: String, val title: String, val files: List<String>, val added: List<String>) {
    /** ¿Alguna línea agregada contiene este fragmento? Sirve para anclar un comentario al código del PR. */
    fun adds(fragment: String): Boolean = added.any { fragment in it }
}

/** Qué tan grave es lo que marca un comentario. Se marca lo que cambia el comportamiento antes que el estilo. */
enum class Severity { BLOCKER, MAJOR, MINOR, NIT }

/**
 * Un comentario de revisión: dónde (un fragmento del código agregado), qué riesgo concreto hay y qué se pide. Un buen
 * comentario dice el **porqué**: "esto se traga la cancelación y el job no termina", no "no uses runCatching".
 */
data class ReviewComment(val anchor: String, val severity: Severity, val risk: String, val request: String)

private fun resource(path: String): String =
    checkNotNull(PullRequest::class.java.getResource("/prreview/$path")) { "no está el recurso prreview/$path" }.readText()

/** Los nombres de los PRs, en orden (`index.txt`: un recurso dentro de un jar no se puede listar como un directorio). */
fun pullRequestNames(): List<String> = resource("index.txt").lines().map { it.trim() }.filter { it.isNotEmpty() }

/** Lee un diff: la primera línea es el título; los archivos salen de `+++ b/…`; las líneas agregadas, de `+…`. */
fun loadPullRequest(name: String): PullRequest {
    val lines = resource("$name.diff").lines()
    val files = lines.filter { it.startsWith("+++ b/") }.map { it.removePrefix("+++ b/") }
    val added = lines.filter { it.startsWith("+") && !it.startsWith("+++") }.map { it.substring(1) }
    return PullRequest(name, lines.first(), files, added)
}

fun allPullRequests(): List<PullRequest> = pullRequestNames().map(::loadPullRequest)
