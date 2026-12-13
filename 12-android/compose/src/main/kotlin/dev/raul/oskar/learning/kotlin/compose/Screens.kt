package dev.raul.oskar.learning.kotlin.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.raul.oskar.learning.kotlin.cases.Tick
import dev.raul.oskar.learning.kotlin.cases.candleOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.take

/** El color de fondo de una fila según el movimiento: verde si subió, rojo si bajó. */
fun Move.background(): Color = when (this) {
    Move.UP -> Color(0xFFDFF5E1)
    Move.DOWN -> Color(0xFFFADBD8)
    Move.FLAT -> Color.Transparent
}

/**
 * Una fila, *stateless*: recibe lo que muestra y avisa el clic (state hoisting). No sabe de dónde vienen los precios ni
 * qué pasa al tocarla. `testTag` identifica la fila sin depender del texto (que cambia al traducir).
 */
@Composable
fun TickerRow(quote: Quote, onClick: (String) -> Unit, recompositions: Recompositions? = null) {
    recompositions?.Track(quote.ticker)
    Row(
        Modifier
            .fillMaxWidth()
            .testTag("row-${quote.ticker}")
            .clickable { onClick(quote.ticker) }
            .background(quote.move.background())
            .padding(12.dp),
    ) {
        Text(quote.ticker, Modifier.weight(1f))
        Text(quote.price.toPlainString(), Modifier.testTag("price-${quote.ticker}"))
    }
}

/**
 * La lista perezosa: `key = { it.ticker }` le dice a Compose qué fila es cuál. Sin la clave, las filas se identifican
 * por posición: al reordenar, el estado de cada fila queda pegado a la posición, no al ticker.
 */
@Composable
fun TickerList(board: PriceBoard, onClick: (String) -> Unit, recompositions: Recompositions? = null, useKeys: Boolean = true) {
    LazyColumn(Modifier.testTag("tickers")) {
        if (useKeys) items(board.quotes, key = { it.ticker }) { TickerRow(it, onClick, recompositions) }
        else items(board.quotes) { TickerRow(it, onClick, recompositions) }
    }
}

/** La fila de un tipo inestable ([LiveQuote]), para comparar cuándo se salta. */
@Composable
fun LiveRow(quote: LiveQuote, recompositions: Recompositions) {
    recompositions.Track(quote.ticker)
    Text("${quote.ticker} ${quote.price}")
}

@Composable
fun LiveList(quotes: List<LiveQuote>, recompositions: Recompositions) {
    Column { quotes.forEach { key(it.ticker) { LiveRow(it, recompositions) } } }
}

/** Una fila con estado propio (marcada como favorita): sirve para ver qué pasa con ese estado al reordenar sin `key`. */
@Composable
fun FavoriteRow(quote: Quote) {
    var favorite by remember { mutableStateOf(false) }
    Text(
        (if (favorite) "★ " else "") + quote.ticker,
        Modifier.testTag("fav-${quote.ticker}").clickable { favorite = !favorite },
    )
}

@Composable
fun FavoriteList(quotes: List<Quote>, useKeys: Boolean) {
    LazyColumn {
        if (useKeys) items(quotes, key = { it.ticker }) { FavoriteRow(it) }
        else items(quotes) { FavoriteRow(it) }
    }
}

/**
 * El detalle de un ticker: junta los primeros `count` ticks del feed y muestra su vela. `LaunchedEffect(ticker)`:
 * el efecto se reinicia si cambia el ticker. Con `LaunchedEffect(Unit)` correría una sola vez y quedaría mostrando el
 * ticker anterior (prueba `LaunchedEffect keyed by Unit keeps the old ticker`).
 */
@Composable
fun CandleDetail(ticker: String, feed: () -> Flow<Tick>, count: Int, keyedByTicker: Boolean = true) {
    var text by remember { mutableStateOf("…") }
    val key: Any = if (keyedByTicker) ticker else Unit
    LaunchedEffect(key) {
        val ticks = feed().filter { it.ticker == ticker }.take(count).toList()
        text = candleOf(ticks).let { "${it.ticker} O ${it.open} H ${it.high} L ${it.low} C ${it.close}" }
    }
    Text(text, Modifier.testTag("candle"))
}

/** El orden de los modificadores: cada uno envuelve a lo que sigue. `size` y luego `padding` no es lo mismo que al revés. */
@Composable
fun ModifierOrder() {
    Column {
        Box(Modifier.testTag("sizeThenPadding").size(100.dp).padding(10.dp))       // mide 100: el padding va adentro
        Box(Modifier.testTag("paddingThenSize").padding(10.dp).size(100.dp))       // mide 120: el padding va afuera
    }
}

/** Un cálculo caro dentro de la composición: sin `remember(key)` se repetiría en cada recomposición. */
var expensiveCalls = 0
fun expensiveSummary(board: PriceBoard): String {
    expensiveCalls++
    return board.quotes.joinToString { it.ticker }
}

@Composable
fun Summary(board: PriceBoard, tick: Int, remembered: Boolean) {
    val summary = if (remembered) remember(board) { expensiveSummary(board) } else expensiveSummary(board)
    Text("$summary · $tick", Modifier.testTag("summary"))
}

/** La pantalla completa del lesson: lista y detalle elegido, con el ticker elegido guardado en `rememberSaveable`. */
@Composable
fun PricesScreen(board: PriceBoard, feed: () -> Flow<Tick>) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    Column {
        selected?.let { CandleDetail(it, feed, count = 3) }
        TickerList(board, onClick = { selected = it })
    }
}
