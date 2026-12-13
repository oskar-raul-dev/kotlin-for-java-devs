package dev.raul.oskar.learning.kotlin.cases

import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Random

/**
 * Copia mínima del Mercado (docs/Casos.md, caso B) para `10-ktor`. El modelo es `@Serializable`: el servidor y el
 * cliente comparten **estas** clases, que son el contrato (lección `ktortesting`). Los precios viajan como texto con dos
 * decimales (`"101.25"`): kotlinx-serialization no trae un serializador para `BigDecimal`, y un `Double` perdería la
 * exactitud del dinero.
 */
val TICKERS: List<String> = listOf("ACME", "ORBX", "LUMA", "KAPA", "NUBE")

val REFERENCE_PRICES: Map<String, String> = mapOf(
    "ACME" to "100.00", "ORBX" to "42.50", "LUMA" to "18.20", "KAPA" to "250.00", "NUBE" to "7.35",
)

/** Un precio observado. `seq` crece por ticker. */
@Serializable
data class Tick(val ticker: String, val seq: Int, val price: String)

/** La cotización actual de un ticker, que sirve `GET /quotes/{ticker}`. */
@Serializable
data class Quote(val ticker: String, val price: String, val seq: Int)

/** Una alerta de precio: avisar cuando [ticker] cruce [threshold] hacia arriba ([above]) o hacia abajo. */
@Serializable
data class AlertRule(val ticker: String, val threshold: String, val above: Boolean)

/** Lo que el servidor envía por el WebSocket: un precio o una alerta disparada. */
@Serializable
sealed interface MarketMessage {
    @Serializable data class Price(val tick: Tick) : MarketMessage
    @Serializable data class Alert(val rule: AlertRule, val tick: Tick) : MarketMessage
}

/** Lo que el cliente envía por el WebSocket: a qué tickers se suscribe. */
@Serializable
data class Subscribe(val tickers: Set<String>)

/** El cuerpo de error de la API (lo arma `StatusPages`). */
@Serializable
data class ApiError(val error: String, val detail: String)

fun money(text: String): BigDecimal = BigDecimal(text).setScale(2, RoundingMode.HALF_EVEN)

/** El feed sintético con semilla (el mismo algoritmo que `02-coroutines/cases/Feed.kt`). */
fun tickFeed(seed: Long = 42, steps: Int = 10, tickers: List<String> = TICKERS): List<Tick> {
    val random = Random(seed)
    val prices = tickers.associateWith { money(REFERENCE_PRICES.getValue(it)) }.toMutableMap()
    return buildList {
        for (step in 0 until steps) for (ticker in tickers) {
            val change = BigDecimal.valueOf(random.nextInt(101) - 50L, 4)
            val next = (prices.getValue(ticker) * (BigDecimal.ONE + change)).setScale(2, RoundingMode.HALF_EVEN)
            prices[ticker] = next
            add(Tick(ticker, step, next.toPlainString()))
        }
    }
}
