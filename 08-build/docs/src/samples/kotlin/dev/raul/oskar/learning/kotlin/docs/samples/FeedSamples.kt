package dev.raul.oskar.learning.kotlin.docs.samples

import dev.raul.oskar.learning.kotlin.docs.Candle
import dev.raul.oskar.learning.kotlin.docs.Tick
import dev.raul.oskar.learning.kotlin.docs.candles
import java.math.BigDecimal
import java.time.LocalDate

/** Ejemplos de [candles]. */
object FeedSamples {
    fun dailyCandles(): Candle {
        val day = LocalDate.of(2026, 10, 5)
        val ticks = listOf("140.10", "141.30", "139.80", "140.90").map { Tick("NVDA", day, BigDecimal(it)) }
        val candle = candles(ticks, "NVDA").single()
        check(candle.high == BigDecimal("141.30") && candle.close == BigDecimal("140.90"))
        return candle
    }
}
