package dev.raul.oskar.learning.kotlin.migration14

/**
 * El registro de una migración por saltos: qué se rompe en cada versión de Kotlin para la mini app de `language14`.
 * Cada entrada está **medida**: con `scripts/migration-hops.sh` sobre los archivos de `language14` (avisos y errores reales de
 * cada `kotlinc`) o con `scripts/version-probes.sh <nombre>` (la columna `probe`). No es una lista de la
 * documentación: si una versión nueva cambia algo, se vuelve a medir.
 */
enum class Severity { WARNING, ERROR, BEHAVIOUR, BUILD }

data class Breakage(
    val since: String,                  // primera versión medida donde aparece
    val severity: Severity,
    val construct: String,
    val fix: String,
    val probe: String? = null,          // nombre en scripts/version-probes.sh, si lo hay
)

val BREAKAGES: List<Breakage> = listOf(
    Breakage("1.5", Severity.WARNING, "inline class", "@JvmInline value class", "inline-class"),
    Breakage("1.5", Severity.WARNING, "toUpperCase()/toLowerCase()", "uppercase()/lowercase()", "to-lower-case"),
    Breakage("1.5", Severity.WARNING, "capitalize()", "replaceFirstChar { it.uppercase() }", "capitalize"),
    Breakage("1.5", Severity.WARNING, "Char.toInt()", "Char.code", "char-code"),
    Breakage("1.5", Severity.WARNING, "sumBy { }", "sumOf { }"),
    Breakage("1.5", Severity.BEHAVIOUR, "backend JVM viejo", "backend IR por defecto: otros nombres sintéticos"),
    Breakage("1.5", Severity.BEHAVIOUR, "jvmTarget 1.6 por defecto", "jvmTarget 1.8 por defecto (métodos default posibles)"),
    Breakage("1.6", Severity.WARNING, "when no exhaustivo como sentencia sobre sealed/enum", "todas las ramas o else", "sealed-when-statement"),
    Breakage("1.6", Severity.BUILD, "-Xopt-in=kotlin.RequiresOptIn", "-opt-in=kotlin.RequiresOptIn (y desde 1.7, nada)"),
    Breakage("1.7", Severity.ERROR, "when no exhaustivo como sentencia sobre sealed/enum", "todas las ramas o else", "sealed-when-statement"),
    Breakage("1.7", Severity.BEHAVIOUR, "max()/min() devolvían T?", "vuelven no nulos: max() lanza con la lista vacía", "min-non-null"),
    Breakage("2.0", Severity.BEHAVIOUR, "lambdas como clases (Function1<…>)", "invokedynamic: toString() …\$\$Lambda/0x…"),
    Breakage("2.1", Severity.ERROR, "toUpperCase()/toLowerCase()", "uppercase()/lowercase()", "to-lower-case"),
)

/** Las versiones de los saltos chicos que recomienda la lección, en orden. */
val HOP_PATH: List<String> = listOf("1.4", "1.5", "1.6", "1.7", "1.9", "2.0", "2.1", "2.4")

/** Lo que aparece al pasar de [from] a [to] (exclusivo, inclusivo), en orden de versión. */
fun breakagesBetween(from: String, to: String): List<Breakage> =
    BREAKAGES.filter { compareVersions(it.since, from) > 0 && compareVersions(it.since, to) <= 0 }
        .sortedWith(Comparator { a, b -> compareVersions(a.since, b.since) })

/** Lo que es **error** en [version]: lo que hay que arreglar antes de poder compilar ahí. */
fun errorsAt(version: String): List<Breakage> =
    BREAKAGES.filter { it.severity == Severity.ERROR && compareVersions(it.since, version) <= 0 }

/** "1.10" > "1.9": comparar por partes numéricas, no como texto. */
fun compareVersions(a: String, b: String): Int {
    val pa = a.split('.').map { it.toInt() }
    val pb = b.split('.').map { it.toInt() }
    for (i in 0 until maxOf(pa.size, pb.size)) {
        val c = pa.getOrElse(i) { 0 }.compareTo(pb.getOrElse(i) { 0 })
        if (c != 0) return c
    }
    return 0
}
