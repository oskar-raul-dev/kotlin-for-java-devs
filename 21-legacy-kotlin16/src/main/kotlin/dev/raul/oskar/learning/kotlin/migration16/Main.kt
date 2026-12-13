package dev.raul.oskar.learning.kotlin.migration16

import java.io.File

fun main() {
    println("Plan de migración Boot 2.7 → 3 → 4:")
    PLAN.forEach { println("  ${it.id}. ${it.title}: ${it.changes.joinToString("; ")} → ${it.verify}") }
    val root = File("boot27/src/main/kotlin")
    println("\nInventario de ${root.path}:")
    inventory(root).forEach { (decision, names) -> println("  $decision: ${names.joinToString()}") }
    val file = File(root, "dev/raul/oskar/learning/kotlin/boot27/BankProperties.kt")
    val rewrite = migrateImports(file.readText())
    println("\n${file.name}: ${rewrite.changes.count { it.decision == Decision.MIGRATE }} imports a jakarta; notas: ${rewrite.notes}")
}
