package dev.raul.oskar.learning.kotlin.webflux

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** Un precio del Mercado (tickers y precios inventados, los cinco del caso). */
data class Tick(val ticker: String, val seq: Int, val price: BigDecimal)

val REFERENCE_PRICES: Map<String, BigDecimal> = mapOf(
    "ACME" to BigDecimal("100.00"), "ORBX" to BigDecimal("42.50"), "LUMA" to BigDecimal("18.20"),
    "KAPA" to BigDecimal("250.00"), "NUBE" to BigDecimal("7.35"),
)

/**
 * El feed de precios como `Flow` frío: cada suscriptor recibe su propia caminata (semilla fija, ±0.5 % por paso, como
 * `02-coroutines/cases/Feed.kt`), con una pausa entre ticks. `count` acota el feed (las pruebas no esperan para siempre).
 */
@Component
class PriceFeed {
    fun ticks(ticker: String, count: Int, every: Duration = 50.milliseconds, seed: Long = 42): Flow<Tick> = flow {
        val random = Random(seed)
        var price = REFERENCE_PRICES[ticker] ?: throw IllegalArgumentException("ticker desconocido: $ticker")
        repeat(count) { seq ->
            val change = BigDecimal.valueOf(random.nextInt(101) - 50L, 4)
            price = (price * (BigDecimal.ONE + change)).setScale(2, RoundingMode.HALF_EVEN)
            emit(Tick(ticker, seq, price))
            delay(every)
        }
    }
}
