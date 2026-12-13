package dev.raul.oskar.learning.kotlin.compose

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.raul.oskar.learning.kotlin.cases.Tick
import dev.raul.oskar.learning.kotlin.cases.priceFeed
import dev.raul.oskar.learning.kotlin.cases.referencePrices
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal
import kotlin.test.assertEquals

/**
 * Pruebas de UI de Compose en la JVM: `createComposeRule()` sobre Robolectric. La misma API corre en el emulador
 * (androidTest). Compose espera solo a que la UI quede quieta: no hay `Thread.sleep`.
 */
@RunWith(AndroidJUnit4::class)
class ComposeTest {

    @get:Rule
    val rule = createComposeRule()

    private val start = PriceBoard.of(referencePrices)
    private fun tick(ticker: String, price: String) = Tick(ticker, BigDecimal(price), 0)

    @Test
    fun `a price change highlights only that row and recomposes only that row`() {
        val counter = Recompositions()
        var board by mutableStateOf(start)
        rule.setContent { TickerList(board, onClick = {}, recompositions = counter) }
        counter.reset()
        board = board.apply(tick("NVDA", "141.00"))
        rule.waitForIdle()
        // La fila es clickable y fusiona la semántica de sus hijos: el texto se busca en el árbol sin fusionar.
        rule.onNodeWithTag("price-NVDA", useUnmergedTree = true).assertTextEquals("141.00")
        assertEquals(1, counter["NVDA"])
        assertEquals(0, counter["AAPL"])                                  // las demás filas se saltaron
        assertEquals(Move.UP, board.quotes.first { it.ticker == "NVDA" }.move)
    }

    @Test
    fun `a stable row is compared with equals - new instances with equal data are skipped`() {
        val counter = Recompositions()
        var board by mutableStateOf(start)
        rule.setContent { TickerList(board, onClick = {}, recompositions = counter) }
        counter.reset()
        board = board.applyCopyingAll(tick("NVDA", "141.00"))              // mismos datos, instancias nuevas
        rule.waitForIdle()
        assertEquals(1, referencePrices.keys.sumOf { counter[it] })       // solo NVDA: Quote es estable
    }

    @Test
    fun `an unstable row is compared by identity - new instances recompose every row`() {
        val counter = Recompositions()
        var quotes by mutableStateOf(referencePrices.map { (t, p) -> LiveQuote(t, p) })
        rule.setContent { LiveList(quotes, counter) }
        counter.reset()
        quotes = quotes.map { it.copy() }                                 // mismos datos, instancias nuevas
        rule.waitForIdle()
        assertEquals(referencePrices.size, referencePrices.keys.sumOf { counter[it] })
    }

    @Test
    fun `without keys, row state sticks to the position when the list is reordered`() {
        var quotes by mutableStateOf(start.quotes)
        var useKeys by mutableStateOf(false)
        rule.setContent { FavoriteList(quotes, useKeys) }
        rule.onNodeWithTag("fav-AAPL").performClick()                     // AAPL (posición 0) favorito
        quotes = quotes.reversed()                                        // AAPL pasa al final
        rule.waitForIdle()
        rule.onNodeWithTag("fav-GOOG").assertTextEquals("★ GOOG")         // la estrella quedó en la posición 0
    }

    @Test
    fun `with keys, row state follows the item`() {
        var quotes by mutableStateOf(start.quotes)
        rule.setContent { FavoriteList(quotes, useKeys = true) }
        rule.onNodeWithTag("fav-AAPL").performClick()
        quotes = quotes.reversed()
        rule.waitForIdle()
        rule.onNodeWithTag("fav-AAPL").assertTextEquals("★ AAPL")
        rule.onNodeWithTag("fav-GOOG").assertTextEquals("GOOG")
    }

    @Test
    fun `clicking a row selects the ticker and shows its candle`() {
        rule.setContent { PricesScreen(start, feed = { priceFeed(seed = 7, count = 200) }) }
        rule.onNodeWithTag("row-MSFT").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("candle").assertTextEquals(
            kotlinx.coroutines.runBlocking {
                val ticks = mutableListOf<Tick>()
                priceFeed(seed = 7, count = 200).collect { if (it.ticker == "MSFT" && ticks.size < 3) ticks += it }
                dev.raul.oskar.learning.kotlin.cases.candleOf(ticks).let { "MSFT O ${it.open} H ${it.high} L ${it.low} C ${it.close}" }
            },
        )
    }

    @Test
    fun `LaunchedEffect keyed by Unit keeps the old ticker`() {
        val feed = { flowOf(tick("AAPL", "1.00"), tick("MSFT", "2.00")) }
        var ticker by mutableStateOf("AAPL")
        rule.setContent { CandleDetail(ticker, feed, count = 1, keyedByTicker = false) }
        rule.onNodeWithTag("candle").assertTextEquals("AAPL O 1.00 H 1.00 L 1.00 C 1.00")
        ticker = "MSFT"
        rule.waitForIdle()
        rule.onNodeWithTag("candle").assertTextEquals("AAPL O 1.00 H 1.00 L 1.00 C 1.00")   // no se reinició
    }

    @Test
    fun `LaunchedEffect keyed by the ticker restarts when it changes`() {
        val feed = { flowOf(tick("AAPL", "1.00"), tick("MSFT", "2.00")) }
        var ticker by mutableStateOf("AAPL")
        rule.setContent { CandleDetail(ticker, feed, count = 1) }
        ticker = "MSFT"
        rule.waitForIdle()
        rule.onNodeWithTag("candle").assertTextEquals("MSFT O 2.00 H 2.00 L 2.00 C 2.00")
    }

    @Test
    fun `modifier order changes the size`() {
        rule.setContent { ModifierOrder() }
        val inner = rule.onNodeWithTag("sizeThenPadding").getBoundsInRoot()
        val outer = rule.onNodeWithTag("paddingThenSize").getBoundsInRoot()
        assertEquals(100.dp, inner.right - inner.left)                     // size(100) y el padding adentro: 100
        assertEquals(120.dp, outer.right - outer.left)                     // padding(10) envuelve a size(100): 120
    }

    @Test
    fun `remember with a key avoids repeating an expensive computation on every recomposition`() {
        var tickCount by mutableStateOf(0)
        expensiveCalls = 0
        rule.setContent { Summary(start, tickCount, remembered = true) }
        repeat(3) { tickCount++; rule.waitForIdle() }
        assertEquals(1, expensiveCalls)
    }

    @Test
    fun `without remember the expensive computation runs on every recomposition`() {
        var tickCount by mutableStateOf(0)
        expensiveCalls = 0
        rule.setContent { Summary(start, tickCount, remembered = false) }
        repeat(3) { tickCount++; rule.waitForIdle() }
        assertEquals(4, expensiveCalls)                                    // la primera composición y tres más
    }
}
