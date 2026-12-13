package dev.raul.oskar.learning.kotlin.prreview

/** `./gradlew -p 25-interview run -Plesson=prreview`: los PRs del material y la revisión del PR 01. */
fun main() {
    println("PRs para revisar:")
    allPullRequests().forEach { pr -> println("  ${pr.name}: ${pr.title} (${pr.files.size} archivo, ${pr.added.size} líneas agregadas)") }

    val pr01 = loadPullRequest("pr01-runcatching-poller")
    println("\nRevisión del PR 01:")
    pr01Review.forEach { c ->
        val found = if (pr01.adds(c.anchor)) "✓" else "✗ (ancla no encontrada)"
        println("  [${c.severity}] `${c.anchor}` $found\n    Riesgo: ${c.risk}\n    Pedido: ${c.request}")
    }
}
