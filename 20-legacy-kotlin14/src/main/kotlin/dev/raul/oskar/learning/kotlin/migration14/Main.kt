package dev.raul.oskar.learning.kotlin.migration14

fun main() {
    println("Saltos recomendados: ${HOP_PATH.joinToString(" → ")}")
    for ((from, to) in HOP_PATH.zipWithNext()) {
        val found = breakagesBetween(from, to)
        if (found.isEmpty()) continue
        println("\n$from → $to")
        found.forEach { println("  [${it.severity}] ${it.construct} → ${it.fix}") }
    }
    println("\nPara compilar en 2.4 hay que arreglar antes: ${errorsAt("2.4").map { it.construct }.distinct()}")
    println("Portable: ${portableNormalizeTicker(" acme ")} · ${portableDisplayName("aCME")} · ${portableChecksum("ACME")}")
}
