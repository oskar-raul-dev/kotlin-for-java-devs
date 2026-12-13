package dev.raul.oskar.learning.kotlin.migration16

import java.io.File

/**
 * El corazón de la migración de Boot 2.7 a Boot 3: `javax.*` → `jakarta.*`. Pero **no todo** `javax` cambia: los
 * paquetes de Jakarta EE (antes Java EE) pasan a `jakarta`; los que son del JDK se quedan. Un reemplazo de texto
 * `javax` → `jakarta` rompe `javax.crypto`, `javax.sql` o `javax.net`, que no existen como `jakarta`.
 */

/** Los paquetes de Jakarta EE que usa un servicio Spring típico, con su nombre nuevo (el sufijo no cambia). */
val JAKARTA_EE_PACKAGES: List<String> = listOf(
    "javax.persistence", "javax.validation", "javax.servlet", "javax.transaction", "javax.inject",
    "javax.annotation", "javax.ws.rs", "javax.mail", "javax.json", "javax.xml.bind", "javax.websocket", "javax.el",
)

/**
 * Paquetes `javax` que son del JDK (o de otra especificación) y **no** cambian, aunque empiecen igual que uno de
 * Jakarta EE. Se comprueban antes que [JAKARTA_EE_PACKAGES]: `javax.transaction.xa` es del JDK aunque
 * `javax.transaction` sea de Jakarta EE, y `javax.annotation.processing` es del compilador.
 */
val JDK_PACKAGES: List<String> = listOf(
    "javax.crypto", "javax.sql", "javax.net", "javax.security", "javax.naming", "javax.management",
    "javax.xml.parsers", "javax.xml.transform", "javax.xml.stream", "javax.xml.xpath", "javax.transaction.xa",
    "javax.annotation.processing", "javax.annotation.Nullable", "javax.annotation.Nonnull", "javax.swing",
    "javax.imageio", "javax.lang.model", "javax.tools", "javax.script",
)

enum class Decision { MIGRATE, KEEP, UNKNOWN }

data class ImportChange(val line: Int, val before: String, val after: String, val decision: Decision)

data class Rewrite(val source: String, val changes: List<ImportChange>, val notes: List<String>)

/** Qué hacer con un nombre calificado que empieza con `javax.`. */
fun decide(qualified: String): Decision = when {
    !qualified.startsWith("javax.") -> Decision.KEEP
    JDK_PACKAGES.any { qualified == it || qualified.startsWith("$it.") } -> Decision.KEEP
    JAKARTA_EE_PACKAGES.any { qualified == it || qualified.startsWith("$it.") } -> Decision.MIGRATE
    else -> Decision.UNKNOWN
}

private val IMPORT = Regex("""^import\s+(javax\.[\w.*]+)""")

/**
 * Reescribe los `import javax…` de un archivo Kotlin: los de Jakarta EE a `jakarta`, los del JDK intactos, y los
 * desconocidos intactos con una nota (que los revise una persona). Además deja notas para lo que la migración de Boot
 * pide cambiar y no es un `import` (como `@ConstructorBinding`).
 */
fun migrateImports(source: String): Rewrite {
    val changes = mutableListOf<ImportChange>()
    val notes = mutableListOf<String>()
    val lines = source.lines().mapIndexed { i, line ->
        val match = IMPORT.find(line.trim()) ?: return@mapIndexed line
        val qualified = match.groupValues[1]
        when (val decision = decide(qualified)) {
            Decision.MIGRATE -> {
                val after = "jakarta" + qualified.removePrefix("javax")
                changes += ImportChange(i + 1, qualified, after, decision)
                line.replace(qualified, after)
            }
            Decision.KEEP -> line.also { changes += ImportChange(i + 1, qualified, qualified, decision) }
            Decision.UNKNOWN -> line.also {
                changes += ImportChange(i + 1, qualified, qualified, decision)
                notes += "línea ${i + 1}: $qualified no está en ninguna lista: revisar a mano"
            }
        }
    }
    if (source.contains("@ConstructorBinding")) {
        notes += "@ConstructorBinding: en Boot 3 sobra con un solo constructor (y cambió de paquete): quitarla"
    }
    if (source.contains("UNPROCESSABLE_ENTITY")) {
        notes += "HttpStatus.UNPROCESSABLE_ENTITY: deprecado en Spring 7 a favor de UNPROCESSABLE_CONTENT"
    }
    return Rewrite(lines.joinToString("\n"), changes, notes)
}

/** El inventario de un árbol de fuentes: cada `import javax…` con su decisión. Lo primero de un plan de migración. */
fun inventory(root: File): Map<Decision, List<String>> =
    root.walkTopDown().filter { it.isFile && it.extension == "kt" }
        .flatMap { file -> file.readLines().mapNotNull { IMPORT.find(it.trim())?.groupValues?.get(1) } }
        .distinct().sorted()
        .groupBy(::decide)
