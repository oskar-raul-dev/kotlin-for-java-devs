package dev.raul.oskar.learning.kotlin.server

import dev.raul.oskar.learning.kotlin.cases.AlertRule
import dev.raul.oskar.learning.kotlin.cases.MarketMessage
import dev.raul.oskar.learning.kotlin.cases.Quote
import dev.raul.oskar.learning.kotlin.cases.Tick
import dev.raul.oskar.learning.kotlin.cases.money
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import java.util.concurrent.CopyOnWriteArrayList

/**
 * El centro del servidor de precios: el último precio por ticker (`StateFlow`) y los mensajes en vivo (`SharedFlow`)
 * que los WebSockets reparten. Sin Spring: una clase normal, creada en `main` (o en la prueba) y pasada al módulo.
 *
 * `extraBufferCapacity` + `DROP_OLDEST`: si un suscriptor se atrasa, pierde los mensajes viejos en vez de frenar a los
 * demás ni al publicador (`02-coroutines/hotflows`).
 */
class PriceHub(bufferPerSubscriber: Int = 64) {
    private val latest = MutableStateFlow<Map<String, Tick>>(emptyMap())
    private val messages = MutableSharedFlow<MarketMessage>(extraBufferCapacity = bufferPerSubscriber, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    private val rules = CopyOnWriteArrayList<AlertRule>()

    val prices: StateFlow<Map<String, Tick>> = latest.asStateFlow()
    val live: SharedFlow<MarketMessage> = messages.asSharedFlow()

    /** Cuántos colectores hay ahora: sirve para comprobar que una sesión cerrada no deja corrutinas vivas. */
    val subscribers: StateFlow<Int> = messages.subscriptionCount

    fun quote(ticker: String): Quote? = latest.value[ticker]?.let { Quote(it.ticker, it.price, it.seq) }

    fun addRule(rule: AlertRule) {
        rules += rule
    }

    fun rules(): List<AlertRule> = rules.toList()

    /** Publica un tick: actualiza el último precio, lo reparte y dispara las alertas que crucen su umbral. */
    fun publish(tick: Tick) {
        var previous: Tick? = null
        latest.update { map -> previous = map[tick.ticker]; map + (tick.ticker to tick) }
        messages.tryEmit(MarketMessage.Price(tick))
        val before = previous ?: return
        for (rule in rules.filter { it.ticker == tick.ticker }) {
            val threshold = money(rule.threshold)
            val wasAbove = money(before.price) > threshold
            val isAbove = money(tick.price) > threshold
            if (wasAbove != isAbove && isAbove == rule.above) messages.tryEmit(MarketMessage.Alert(rule, tick))
        }
    }

    /** Lo que le corresponde a un suscriptor: los precios y las alertas de sus tickers. */
    fun feedFor(tickers: Set<String>): Flow<MarketMessage> = live.filter { message ->
        when (message) {
            is MarketMessage.Price -> message.tick.ticker in tickers
            is MarketMessage.Alert -> message.tick.ticker in tickers
        }
    }
}
