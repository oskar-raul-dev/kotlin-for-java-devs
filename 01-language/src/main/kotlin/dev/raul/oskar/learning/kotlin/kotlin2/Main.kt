package dev.raul.oskar.learning.kotlin.kotlin2

import dev.raul.oskar.learning.kotlin.json.Halt
import dev.raul.oskar.learning.kotlin.json.Quote
import dev.raul.oskar.learning.kotlin.json.Tick
import dev.raul.oskar.learning.kotlin.json.Trade
import java.math.BigDecimal
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

fun main() {
    val trade = Trade("ACME", 1_793_000_000_000, BigDecimal("101.25"), 1_500)
    val quote = Quote("ORBX", 1_793_000_000_000, BigDecimal("50.10"), BigDecimal("50.05"))
    val halt = Halt("LUMA", 1_793_000_000_000, "noticia pendiente")

    println("== Guardas en when [2.2] y exhaustividad por flujo de datos [2.3] ==")
    listOf(trade, trade.copy(quantity = 10), quote, halt).forEach { println("  ${describe(it)} · ${side(it)}") }

    println("\n== Smart casts de K2 [2.0] ==")
    println("supertipo común con ||: ${tickerOf(quote)}; val booleano: ${priceOf(trade)}; lambda inline: ${lastTicker(listOf(halt))}")
    println("propiedad función sin ?.invoke(): ${TradeFeed { println("  recibido ${it.ticker}") }.publish(trade)}")

    println("\n== Stdlib de 2.x ==")
    val registry = IdempotencyRegistry()
    val key = registry.newKey()
    println("Uuid [2.4] $key: ${registry.register(key, "ACC-1 -> ACC-2 10.00")}; repetida: ${registry.register(key, "otra")}")
    val tick = Tick(1, "ACME", 1_793_000_000_000, BigDecimal("101.25"), 10, null, null)
    println("Instant [2.3]: ${tick.instant()}; viejo hace 5 min: ${tick.isStale(Clock.System, 5.minutes)}")
    val fixed = object : Clock { override fun now() = Instant.fromEpochMilliseconds(1_793_000_060_000) }
    println("con un reloj fijo un minuto después: ${tick.isStale(fixed, 5.minutes)}")
    val (hex, base64) = statementDigest(listOf("ACC-1,100.00", "ACC-2,-100.00"))
    println("huella del extracto: ${hex.take(16)}… / ${base64.take(12)}…")
    println("enumEntries [2.0]: ${parseSide("sell")}")
    println("@SubclassOptInRequired [2.1]: ${applyAll(listOf(RoundToCents()), BigDecimal("10.005"))}")

    println("\n== Lo de 2.4 junto ==")
    val log = EventLog()
    val book = QuoteBook()
    with(log) { book.add(quote.copy(bid = BigDecimal("50.00"))) }
    println("libro: ${book.quotes.size} cotización; registro: ${log.lines}")

    println("\n== Lambdas con invokedynamic [2.0] ==")
    println("normal: ${describeLambda(plainTask)}")
    println("@JvmSerializableLambda: ${describeLambda(serializableTask)}")
}
