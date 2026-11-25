package dev.raul.oskar.learning.kotlin.kotlin2

import dev.raul.oskar.learning.kotlin.json.MarketEvent
import dev.raul.oskar.learning.kotlin.json.Quote
import dev.raul.oskar.learning.kotlin.json.Trade
import java.math.BigDecimal

// Smart casts que K2 [2.0] hace y K1 (1.9) no: cada uno, medido con scripts/version-probes.sh (smartcast-*).

/** Al supertipo común con `||`: `x` pasa a ser `MarketEvent`. En 1.9: "unresolved reference". */
fun tickerOf(x: Any): String? = if (x is Trade || x is Quote) x.ticker else null

/** Desde un `val` booleano local: el compilador recuerda qué comprobó. En 1.9: "unresolved reference". */
fun priceOf(event: MarketEvent): BigDecimal? {
    val isTrade = event is Trade
    return if (isTrade) event.price else null
}

/** Una propiedad de tipo función comprobada contra `null` se puede llamar directo. En 1.9 pedía `?.invoke()`. */
class TradeFeed(val onTrade: ((Trade) -> Unit)?) {
    fun publish(trade: Trade): Boolean {
        if (onTrade != null) {
            onTrade(trade)
            return true
        }
        return false
    }
}

/**
 * Una variable que se asigna dentro de la lambda de una función `inline` (`run`): K2 sabe que la lambda ya corrió y
 * permite el smart cast. En 1.9: "smart cast to 'String' is impossible, because 's' is a local variable that is
 * captured by a changing closure".
 */
fun lastTicker(events: List<MarketEvent>): Int {
    var ticker: String? = null
    run { ticker = events.lastOrNull()?.ticker }
    return if (ticker != null) ticker.length else 0
}
