package dev.raul.oskar.learning.kotlin.quality

import java.io.File

/**
 * `./gradlew -p 08-build :quality:check :quality:koverXmlReport :quality:run --console=plain`: resume los reportes que
 * dejaron detekt y Kover en `build/reports` (si todavía no existen, lo dice).
 */
fun main() {
    val detekt = File("build/reports/detekt/detekt.xml")
    val kover = File("build/reports/kover/report.xml")
    if (detekt.exists()) {
        val findings = parseDetekt(detekt.readText())
        println("detekt: ${findings.size} hallazgos ${byRule(findings)}")
    } else {
        println("detekt: falta ${detekt.path} (corre :quality:detekt)")
    }
    if (kover.exists()) {
        parseKover(kover.readText()).forEach { println("Kover ${it.counter}: ${"%.1f".format(it.percent)} %") }
    } else {
        println("Kover: falta ${kover.path} (corre :quality:koverXmlReport)")
    }
}
