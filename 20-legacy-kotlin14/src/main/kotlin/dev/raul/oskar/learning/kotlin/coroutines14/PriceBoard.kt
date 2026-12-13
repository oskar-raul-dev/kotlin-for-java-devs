package dev.raul.oskar.learning.kotlin.coroutines14

import dev.raul.oskar.learning.kotlin.cases.Tick
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.BroadcastChannel
import kotlinx.coroutines.channels.ConflatedBroadcastChannel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asFlow
import java.math.BigDecimal

/** Un cruce de umbral: el precio de [ticker] pasó por encima ([above]) o por debajo de su umbral. */
data class Alert(val ticker: String, val price: BigDecimal, val above: Boolean)

/**
 * El tablero de precios del Mercado: último precio por ticker y alertas de cruce de umbral. La misma interfaz con dos
 * implementaciones, la de 2020 ([LegacyPriceBoard]) y su migración ([ModernPriceBoard]), para que la misma batería de
 * pruebas corra contra las dos (`Coroutines14Test`).
 */
interface PriceBoard {
    /** El último precio de cada ticker, ahora. */
    val snapshot: Map<String, BigDecimal>

    /** Cada cambio del tablero (un mapa completo por publicación). */
    val prices: Flow<Map<String, BigDecimal>>

    /** Las alertas, en caliente: lo que se emite sin suscriptores se pierde. */
    val alerts: Flow<Alert>

    suspend fun publish(tick: Tick)

    fun close()
}

/** Lógica común de umbrales: devuelve la alerta si [previous] → [current] cruzó [threshold]. */
fun crossing(ticker: String, previous: BigDecimal?, current: BigDecimal, threshold: BigDecimal?): Alert? {
    if (previous == null || threshold == null) return null
    val wasAbove = previous > threshold
    val isAbove = current > threshold
    return if (wasAbove != isAbove) Alert(ticker, current, isAbove) else null
}

/**
 * Como se escribía con kotlinx-coroutines 1.4.3: `ConflatedBroadcastChannel` para el último valor y `BroadcastChannel`
 * para los eventos. Las dos clases eran experimentales en 1.4.3 (aviso de `ExperimentalCoroutinesApi`, medido) y en
 * 1.11.0 son deprecación con **error**: este archivo no compila en la base. Y `asFlow()` sobre un canal de broadcast
 * pedía además `FlowPreview` (medido).
 */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class LegacyPriceBoard(private val thresholds: Map<String, BigDecimal>) : PriceBoard {
    private val latest = ConflatedBroadcastChannel<Map<String, BigDecimal>>(emptyMap())
    private val alertChannel = BroadcastChannel<Alert>(capacity = 16)

    override val snapshot: Map<String, BigDecimal> get() = latest.value

    override val prices: Flow<Map<String, BigDecimal>> get() = latest.asFlow()

    override val alerts: Flow<Alert> get() = alertChannel.asFlow()

    /** La API de la época: una suscripción explícita que **hay que cancelar** (si no, queda abierta). */
    fun openPriceSubscription(): ReceiveChannel<Map<String, BigDecimal>> = latest.openSubscription()

    override suspend fun publish(tick: Tick) {
        val previous = latest.value
        latest.send(previous + (tick.ticker to tick.price))
        crossing(tick.ticker, previous[tick.ticker], tick.price, thresholds[tick.ticker])?.let { alertChannel.send(it) }
    }

    override fun close() {
        latest.close()
        alertChannel.close()
    }
}

/**
 * La migración, ya posible en 1.4.3 (`StateFlow` y `SharedFlow` estables, sin aviso: medido): `MutableStateFlow` para
 * el último valor y `MutableSharedFlow` para los eventos, con buffer extra para no suspender al publicar.
 *
 * Diferencia de comportamiento: `StateFlow` descarta un valor igual (`equals`) al actual; el canal conflado no.
 */
class ModernPriceBoard(private val thresholds: Map<String, BigDecimal>) : PriceBoard {
    private val latest = MutableStateFlow<Map<String, BigDecimal>>(emptyMap())
    private val alertFlow = MutableSharedFlow<Alert>(replay = 0, extraBufferCapacity = 16)

    override val snapshot: Map<String, BigDecimal> get() = latest.value

    override val prices: Flow<Map<String, BigDecimal>> get() = latest

    override val alerts: Flow<Alert> get() = alertFlow

    override suspend fun publish(tick: Tick) {
        val previous = latest.value
        latest.value = previous + (tick.ticker to tick.price)
        crossing(tick.ticker, previous[tick.ticker], tick.price, thresholds[tick.ticker])?.let { alertFlow.emit(it) }
    }

    override fun close() = Unit                          // un flow no se cierra: se cancela quien lo colecciona
}
