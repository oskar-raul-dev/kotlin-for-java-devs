package dev.raul.oskar.learning.kotlin.quality

import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

/** Un hallazgo de detekt: la regla, el archivo (sin ruta) y la línea. */
data class Finding(val rule: String, val file: String, val line: Int)

/** Cobertura de un contador de Kover (LINE, INSTRUCTION, BRANCH…): cubiertas y no cubiertas. */
data class Coverage(val counter: String, val covered: Int, val missed: Int) {
    /** El porcentaje cubierto, de 0 a 100 (100 si no hay nada que cubrir). */
    val percent: Double get() = if (covered + missed == 0) FULL else covered * FULL / (covered + missed)

    private companion object {
        const val FULL = 100.0
    }
}

private fun elements(xml: String, tag: String): List<Element> {
    val factory = DocumentBuilderFactory.newInstance().apply {
        // Los reportes traen DOCTYPE; no se descarga nada de la red para leerlos.
        setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
    }
    val document = factory.newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray()))
    val nodes = document.getElementsByTagName(tag)
    return (0 until nodes.length).map { nodes.item(it) as Element }
}

/**
 * Lee el reporte de detekt en formato checkstyle (`build/reports/detekt/detekt.xml`): un `<file>` por archivo con un
 * `<error>` por hallazgo, cuya `source` es `detekt.<Regla>`.
 */
fun parseDetekt(xml: String): List<Finding> = elements(xml, "file").flatMap { file ->
    val name = file.getAttribute("name").substringAfterLast('/')
    val errors = file.getElementsByTagName("error")
    (0 until errors.length).map { i ->
        val error = errors.item(i) as Element
        Finding(error.getAttribute("source").removePrefix("detekt."), name, error.getAttribute("line").toInt())
    }
}

/**
 * Lee los totales del reporte XML de Kover (`build/reports/kover/report.xml`, formato de JaCoCo): los `<counter>` que
 * cuelgan directo de `<report>`, no los de cada paquete o clase.
 */
fun parseKover(xml: String): List<Coverage> = elements(xml, "counter")
    .filter { (it.parentNode as Element).tagName == "report" }
    .map { Coverage(it.getAttribute("type"), it.getAttribute("covered").toInt(), it.getAttribute("missed").toInt()) }

/** Los hallazgos agrupados por regla, de la más repetida a la menos (para decidir qué arreglar o suprimir primero). */
fun byRule(findings: List<Finding>): List<Pair<String, Int>> =
    findings.groupingBy { it.rule }.eachCount().toList().sortedWith(compareBy({ -it.second }, { it.first }))

/** ¿Pasa la regla de cobertura? Como `minBound` de Kover: el porcentaje de líneas cubiertas, contra el mínimo. */
fun meetsBound(coverage: List<Coverage>, minPercent: Int, counter: String = "LINE"): Boolean =
    (coverage.firstOrNull { it.counter == counter }?.percent ?: 0.0) >= minPercent
