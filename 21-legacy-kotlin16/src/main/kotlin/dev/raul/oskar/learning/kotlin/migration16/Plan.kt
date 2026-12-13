package dev.raul.oskar.learning.kotlin.migration16

/**
 * El plan de la migración de `boot27` a Boot 3, en pasos chicos con las pruebas de contrato en verde en cada uno
 * (como `20-legacy-kotlin14/migration14`, pero con Spring). Las versiones que fija cada Boot están medidas en sus BOM
 * de Maven Central: Boot 2.7.18 fija Kotlin 1.6.21 y Hibernate 5.6.15; Boot 3.0.0, Kotlin 1.7.21, Hibernate 6.1.5 y
 * Spring 6.0.2; Boot 3.5.0, Kotlin 1.9.25 y Hibernate 6.6.15; Boot 4.2.0 (`09-spring`), Kotlin 2.4.21 y Hibernate 7.4.15.
 */
data class Step(val id: Int, val title: String, val changes: List<String>, val verify: String)

val PLAN: List<Step> = listOf(
    Step(1, "JDK 17 con Boot 2.7", listOf("toolchain 17 (el track ya está ahí)"), "contrato en verde en Boot 2.7.18"),
    Step(2, "Limpiar lo deprecado de Boot 2.7", listOf("SecurityFilterChain en vez de WebSecurityConfigurerAdapter", "propiedades renombradas (spring-boot-properties-migrator)"), "contrato en verde, sin avisos de deprecación de Boot"),
    Step(3, "Inventario de javax y de librerías", listOf("inventory() sobre las fuentes", "librerías sin versión jakarta"), "lista de MIGRATE/KEEP/UNKNOWN revisada"),
    Step(4, "Boot 3.0 + jakarta + Kotlin 1.7.21", listOf("javax → jakarta (migrateImports)", "quitar @ConstructorBinding", "ProblemDetail en vez del Problem a mano"), "contrato en verde en Boot 3.0"),
    Step(5, "Hibernate 6: consultas y tipos", listOf("HQL más estricto", "SQL generado distinto: probar contra PostgreSQL, no H2"), "contrato en verde contra PostgreSQL real"),
    Step(6, "Boot 3.x → 4.x y Kotlin 2.x", listOf("Kotlin 1.9 → 2.x (K2: lecciones del track 19)", "Jackson 3, Spring 7"), "contrato en verde en la versión de 09-spring"),
)

/** Ningún paso cambia dos cosas grandes a la vez: Spring, Kotlin y Hibernate van en pasos distintos salvo el 4. */
fun stepsTouching(word: String): List<Int> = PLAN.filter { s -> s.changes.any { it.contains(word, ignoreCase = true) } || s.title.contains(word, ignoreCase = true) }.map { it.id }
