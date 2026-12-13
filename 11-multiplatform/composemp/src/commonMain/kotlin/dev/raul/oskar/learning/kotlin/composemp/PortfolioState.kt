package dev.raul.oskar.learning.kotlin.composemp

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.raul.oskar.learning.kotlin.kmp.Cents
import dev.raul.oskar.learning.kotlin.kmp.PortfolioRow
import dev.raul.oskar.learning.kotlin.kmp.Position
import dev.raul.oskar.learning.kotlin.kmp.portfolioRows
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

// El estado del tablero: inmutable y comparable. La UI es una función de este estado (Portfolio.kt).

/** Una fila con su dirección de cambio: la UI resalta la fila cuyo precio acaba de subir o bajar. */
@Immutable
data class RowState(val row: PortfolioRow, val change: Int)

@Immutable
data class PortfolioState(val rows: List<RowState> = emptyList()) {
    val total: Cents get() = rows.fold(Cents.ZERO) { acc, r -> acc + r.row.marketValue }
}

/** Arma el estado desde las posiciones y un `Flow` de precios; recuerda el precio anterior para marcar el cambio. */
fun portfolioStates(positions: List<Position>, prices: Flow<Map<String, Cents>>): Flow<PortfolioState> =
    prices.scan(PortfolioState()) { previous, last ->
        val before = previous.rows.associate { it.row.symbol to it.row.last }
        PortfolioState(portfolioRows(positions, last).map { row -> RowState(row, before[row.symbol]?.let { row.last.compareTo(it) } ?: 0) })
    }

/** Un feed de precios en memoria: lo que en `12-android` y en el 🐉 llega por WebSocket. */
class PriceFeed(initial: Map<String, Cents>) {
    private val state = MutableStateFlow(initial)
    val prices: StateFlow<Map<String, Cents>> = state.asStateFlow()

    fun set(symbol: String, price: Cents) = state.update { it + (symbol to price) }
}

/** El ViewModel multiplataforma (lifecycle de JetBrains): sobrevive a la recomposición y expone un `StateFlow`. */
class PortfolioViewModel(positions: List<Position>, feed: PriceFeed) : ViewModel() {
    val state: StateFlow<PortfolioState> =
        portfolioStates(positions, feed.prices).stateIn(viewModelScope, SharingStarted.Eagerly, PortfolioState())
}

/** Posiciones de ejemplo (inventadas). */
val samplePositions = listOf(Position("ACME", 10, Cents(9_500)), Position("NUBE", 100, Cents(800)), Position("KAPA", 2, Cents(24_000)))
val samplePrices = mapOf("ACME" to Cents(10_012), "NUBE" to Cents(735), "KAPA" to Cents(25_140))
