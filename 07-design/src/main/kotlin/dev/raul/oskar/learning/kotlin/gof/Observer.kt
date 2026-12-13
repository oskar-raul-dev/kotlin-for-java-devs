package dev.raul.oskar.learning.kotlin.gof

import dev.raul.oskar.learning.kotlin.cases.Tick
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.filter
import java.math.BigDecimal

// Observer: en Java, una lista de listeners con addListener/removeListener y un bucle que los llama (y la fuga de
// memoria del que se olvidó de quitarse). En Kotlin, un StateFlow (02-coroutines · hotflows): el que colecta se
// suscribe y la cancelación de su corrutina lo desuscribe.

/** El último precio de un ticker, observable. */
class PriceFeed {
    private val last = MutableStateFlow<Tick?>(null)
    val prices: StateFlow<Tick?> = last.asStateFlow()
    fun publish(tick: Tick) {
        last.value = tick
    }
}

/** Una alerta de precio: emite cada vez que el ticker cruza hacia arriba el umbral. */
fun PriceFeed.alertsAbove(symbol: String, threshold: BigDecimal): Flow<String> =
    prices.filterNotNull()
        .filter { it.symbol == symbol && it.price > threshold }
        .map { "${it.symbol} sobre $threshold: ${it.price}" }
