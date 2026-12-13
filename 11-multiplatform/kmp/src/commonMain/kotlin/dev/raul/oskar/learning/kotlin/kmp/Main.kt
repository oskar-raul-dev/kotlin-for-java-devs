package dev.raul.oskar.learning.kotlin.kmp

import kotlin.time.Instant

/** `./gradlew -p 11-multiplatform :kmp:jvmRun`: el mismo código común, corriendo en la JVM. */
fun main() {
    println("Plataforma: ${platformName()} (separador decimal ${NumberStyle().decimalSeparator})")
    val ana = AccountId.of(1234)
    println("Cuenta $ana válida: ${AccountId.parse(ana.value) != null}; ACC-00001234-83 válida: ${AccountId.parse("ACC-00001234-83") != null}")
    println("Comisión de 5 pb sobre ${Cents(100_000)}: ${Cents(100_000).basisPoints(5)}")
    val book = OrderBook()
    book.submit(LimitOrder(1, Side.SELL, Cents.parse("100.10"), 50))
    book.submit(LimitOrder(2, Side.SELL, Cents.parse("100.05"), 30))
    println("Compra de 60 a 100.10: ${book.submit(LimitOrder(3, Side.BUY, Cents.parse("100.10"), 60))}")
    println("Mejor venta que queda: ${book.bestAsk()}")
    val tick = Tick("ACME", Instant.parse("2026-10-26T14:30:00Z"), Cents(10_012), 300)
    println("Tick: $tick")
    portfolioRows(listOf(Position("ACME", 10, Cents(9_500)), Position("NUBE", 100, Cents(800))), mapOf("ACME" to Cents(10_012), "NUBE" to Cents(735)))
        .forEach { println("  $it") }
    println("1.0 escrito por ${platformName()}: ${describe(1.0)}")
}
