package dev.raul.oskar.learning.kotlin.language19

import java.math.BigDecimal

/**
 * Kotlin 1.9.22, el último K1, con el Mercado (docs/Casos.md, caso B; tickers y precios inventados). 1.9 ya trae casi
 * todo lo que la base usa a diario; lo que falta es de 2.x y cada comentario lo dice con la etiqueta medida
 * (`scripts/version-probes.sh`).
 */

/** `entries` `[1.9]`: ya no hace falta `values()`. */
enum class Ticker(val reference: BigDecimal) {
    ACME(BigDecimal("100.00")), ORBX(BigDecimal("42.50")), LUMA(BigDecimal("18.20")),
    KAPA(BigDecimal("250.00")), NUBE(BigDecimal("7.35"));

    companion object {
        fun parse(text: String): Ticker? = entries.firstOrNull { it.name == text.trim().uppercase() }
    }
}

/** `data object` `[1.9]` en una jerarquía sellada: `toString()` legible, `equals` estable. */
sealed interface MarketEvent {
    data class Trade(val ticker: Ticker, val price: BigDecimal, val quantity: Long) : MarketEvent
    data class Quote(val ticker: Ticker, val bid: BigDecimal, val ask: BigDecimal) : MarketEvent
    data object Halt : MarketEvent
}

/** `..<` `[1.9]` y `min()` no nulo `[1.7]`. */
fun lowestOfFirst(prices: List<BigDecimal>, n: Int): BigDecimal = (0..<minOf(n, prices.size)).map { prices[it] }.min()

/** `T & Any` `[1.7]`: el primer precio no nulo de una lista con huecos. */
fun <T> firstPresent(values: List<T>): T & Any = values.firstNotNullOf { it }

/** `@JvmInline value class` genérica `[1.8]`: un identificador tipado. */
@JvmInline
value class Id<T>(val value: String)

/**
 * Lo que 1.9 **no** tiene, escrito como hay que escribirlo en K1:
 * - Guardas en `when` `[2.2]`: la condición va dentro de la rama, con un `if`.
 * - Smart cast con `||` hacia el supertipo común `[2.0]`: K1 da "unresolved reference" → `when` con una rama por tipo.
 */
fun describe(event: MarketEvent): String = when (event) {
    is MarketEvent.Trade -> if (event.quantity >= 1_000) "bloque de ${event.ticker}" else "trade de ${event.ticker}"
    is MarketEvent.Quote -> "cotización de ${event.ticker}"
    MarketEvent.Halt -> "mercado detenido"
}

fun tickerOf(event: MarketEvent): Ticker? = when (event) {
    is MarketEvent.Trade -> event.ticker                  // K2: if (event is Trade || event is Quote) event.ticker
    is MarketEvent.Quote -> event.ticker                  //     con una interfaz común que declare `ticker`
    MarketEvent.Halt -> null
}

/** Plantillas con dólar: `$$"…"` `[2.2]` no existe; en 1.9, `${'$'}`. */
fun priceLabel(ticker: Ticker, price: BigDecimal): String = "${ticker.name}: ${'$'}${price.toPlainString()}"

/** K1 no hace smart cast desde un `val` booleano `[2.0]`: hace falta el cast. */
fun tradeValue(event: MarketEvent): BigDecimal? {
    val isTrade = event is MarketEvent.Trade
    return if (isTrade) (event as MarketEvent.Trade).let { it.price * it.quantity.toBigDecimal() } else null
}
