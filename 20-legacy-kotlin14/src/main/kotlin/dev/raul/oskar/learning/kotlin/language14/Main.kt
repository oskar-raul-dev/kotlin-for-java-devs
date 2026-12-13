package dev.raul.oskar.learning.kotlin.language14

import dev.raul.oskar.learning.kotlin.cases.REFERENCE_PRICES

fun main() {
    println("Kotlin ${KotlinVersion.CURRENT} · JDK ${System.getProperty("java.version")}")
    val lines = REFERENCE_PRICES.map { (t, p) -> " ${t.toLowerCase()} ; ${p.toPlainString()} " } + listOf("", "MALA")
    val results = lines.map(::parseQuote)
    results.forEach { println("  $it") }
    val found = results.filterIsInstance<QuoteResult.Found>()
    println("Mejor y peor: ${bestAndWorst(found)}")
    quoteLines(found).forEach(::println)
    println("Exchange XNOR: ${Exchange.byCode("XNOR")} · displayName: ${displayName("aCME")}")
    println("Ventana: ${Window(3).push(100).push(200).push(300).push(400).average()}")
    println("Versión del .class de este archivo: ${classFileMajor(Window::class.java)} (50 = Java 6)")
    println("Una lambda en 1.4: ${describeLambda(tickerLength)}")
}
