package dev.raul.oskar.learning.kotlin.kotlin25

/** `./gradlew -p 26-kotlin-next run`: lo nuevo de Kotlin 2.5.0, estable y experimental. */
fun main() {
    println("Kotlin ${KotlinVersion.CURRENT}")
    val tick = Tick("ACME", 12_345, 300)
    println("Por nombre: ${describeByName(tick)} · por posición: ${describeByPosition(tick)}")
    println("Un cuarto de vuelta: ${fractionOfTurn(0.25)} rad")
    println("Account::id lo declara ${ownerName(Account::id)}")

    println("Money.Zero = ${Money.Zero}, Money.OneCent = ${Money.OneCent}, Money.ofUnits(5) = ${Money.ofUnits(5)}")
    val a = Quote(bid = 100, ask = 102)
    println("$a == ${Quote(100, 102)}: ${a == Quote(100, 102)} (spread ${a.spread})")
    println("Buscar ACC-1: ${lookup(setOf("ACC-1"), "ACC-1")} · ACC-9: ${lookup(setOf("ACC-1"), "ACC-9")}")
    val log = mutableListOf<String>()
    val watchlist = mutableSetOf("ACME")
    watch(watchlist, "NVDA", log); watch(watchlist, "ACME", log)
    println("Lista: $watchlist, registro: $log, banner: ${marketBanner(open = false)}")
    println("\"Pago 💸\": ${"Pago 💸".length} Char, ${codePoints("Pago 💸").size} puntos de código")
}
