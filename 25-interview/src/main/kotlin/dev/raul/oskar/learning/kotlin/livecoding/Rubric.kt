package dev.raul.oskar.learning.kotlin.livecoding

import java.time.Duration

// La rúbrica con la que se califica un simulacro (el ⚡ la usa para los cinco). Lo que se evalúa en una entrevista
// técnica no es solo que pase: también cómo se llegó.

/** Un criterio y cuánto pesa. */
data class Criterion(val name: String, val weight: Int)

val rubric = listOf(
    Criterion("Entendió el problema: repitió el enunciado y preguntó los bordes", 2),
    Criterion("Solución correcta: pasan las pruebas normales", 3),
    Criterion("Casos borde: vacío, un elemento, empates, desborde", 2),
    Criterion("Kotlin idiomático y legible (sin !!, nombres claros, data class para resultados)", 1),
    Criterion("Complejidad dicha y justificada", 1),
    Criterion("Narró mientras escribía", 1),
)

/** Un intento registrado: qué simulacro, cuánto tardó y qué criterios cumplió. */
data class Attempt(val problem: String, val took: Duration, val met: Set<String>, val limit: Duration = Duration.ofMinutes(35)) {
    val inTime: Boolean get() = took <= limit
}

/** Puntaje sobre 10. Pasarse del tiempo resta 2 (mínimo 0): en vivo, terminar importa. */
fun score(attempt: Attempt): Int {
    val unknown = attempt.met - rubric.map { it.name }.toSet()
    require(unknown.isEmpty()) { "criterios que no están en la rúbrica: $unknown" }
    val points = rubric.filter { it.name in attempt.met }.sumOf { it.weight }
    return if (attempt.inTime) points else maxOf(0, points - 2)
}
