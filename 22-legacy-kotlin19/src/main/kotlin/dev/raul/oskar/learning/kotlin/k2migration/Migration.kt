package dev.raul.oskar.learning.kotlin.k2migration

/**
 * El paso A7 de este repo como datos: los subpasos, cuántas pruebas pasaron en cada uno y los avisos que aparecieron.
 * Es el formato que pide el ⚡ de la lección para "otro proyecto": un registro que se pueda leer y comprobar.
 */
data class Substep(val id: String, val change: String, val testsGreen: Int, val newCompilerWarnings: Int)

val A7: List<Substep> = listOf(
    Substep("A7.1", "Gradle 9.2.1 → 9.9.1, todavía con Kotlin 1.9.22", 123, 0),
    Substep("A7.2", "Kotlin 1.9.22 → 2.4.21, kotlinx-serialization 1.6.2 → 1.13.0, Kermit 2.0.4 → 2.2.0", 123, 4),
    Substep("A7.3", "Drivers JDBC, H2, slf4j, BOM de JUnit 5.10.3 → 5.14.4", 123, 0),
    Substep("A7.4", "Hibernate 6.6.3 → 7.4.15", 123, 0),
)

/** Un subpaso es seguro si no bajó ninguna prueba respecto del anterior. */
fun unsafeSubsteps(steps: List<Substep>, baseline: Int): List<Substep> {
    var previous = baseline
    return steps.filter { step -> (step.testsGreen < previous).also { previous = step.testsGreen } }
}

/** El subpaso que cambió el compilador es el único que puede traer avisos del compilador. */
fun compilerSubstep(steps: List<Substep>): Substep? = steps.singleOrNull { it.newCompilerWarnings > 0 }
