package dev.raul.oskar.learning.kotlin.coroutines14

import dev.raul.oskar.learning.kotlin.cases.tickFeed
import dev.raul.oskar.learning.kotlin.cases.usd
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield

fun main() = runBlocking {
    val thresholds = mapOf("ACME" to usd("100.00"), "NUBE" to usd("7.35"))
    for (board in listOf(LegacyPriceBoard(thresholds), ModernPriceBoard(thresholds))) {
        val alerts = launch { board.alerts.take(3).toList().forEach { println("  alerta: $it") } }
        yield()                                           // que el colector se suscriba antes de publicar
        tickFeed(steps = 40).forEach { board.publish(it) }
        alerts.cancel()
        println("${board::class.simpleName}: ${board.snapshot}")
        board.close()
    }
}
