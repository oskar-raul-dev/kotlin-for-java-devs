@file:OptIn(ExperimentalTestApi::class)

package dev.raul.oskar.learning.kotlin.composemp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import dev.raul.oskar.learning.kotlin.kmp.Cents
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

/** Pruebas de UI en la JVM (escritorio): la misma UI que corre en Wasm e iOS. */
class ComposempTest {

    private fun state(prices: Map<String, Cents>): PortfolioState =
        runBlocking { portfolioStates(samplePositions, kotlinx.coroutines.flow.flowOf(prices)).take(2).toList().last() }

    @Test
    fun `rows are ordered by market value and the total adds up`() = runComposeUiTest {
        setContent { PortfolioScreen(state(samplePrices)) }
        onNodeWithText("Portafolio").assertExists()
        val y = listOf("ACME", "NUBE", "KAPA").map { onNodeWithTag("row-$it").fetchSemanticsNode().positionInRoot.y }
        assertEquals(y.sorted(), y)                                    // 1001.20, 735.00, 502.80
        onNodeWithTag("total").assertTextEquals("Valor total: 2239.00")
        onNodeWithTag("pnl-ACME").assertTextEquals("51.20")
    }

    @Test
    fun `a price change highlights its row`() = runComposeUiTest {
        val feed = PriceFeed(samplePrices)
        val viewModel = PortfolioViewModel(samplePositions, feed)
        setContent { App(viewModel) }
        onNodeWithTag("change-ACME").assertTextEquals("")
        feed.set("ACME", Cents(10_100))
        // El ViewModel colecta en Dispatchers.Main (Swing en escritorio): waitForIdle no lo espera, waitUntil sí.
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithText("▲").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag("change-ACME").assertTextEquals("▲")
        onNodeWithTag("change-NUBE").assertTextEquals("")
        feed.set("NUBE", Cents(700))
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithText("▼").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag("change-NUBE").assertTextEquals("▼")
    }

    @Test
    fun `only the row whose state changed recomposes`() = runComposeUiTest {
        val counter = RecompositionCounter()
        var current by mutableStateOf(state(samplePrices))
        setContent { PortfolioScreen(current, counter) }
        waitForIdle()
        val before = counter.counts.toMap()
        current = state(samplePrices + ("NUBE" to Cents(740)))
        waitForIdle()
        assertEquals(before.getValue("NUBE") + 1, counter.counts.getValue("NUBE"))
        assertEquals(before.getValue("ACME"), counter.counts.getValue("ACME"))  // estable e igual: se saltea
        assertEquals(before.getValue("KAPA"), counter.counts.getValue("KAPA"))
    }

    @Test
    fun `a side effect in the body runs on every recomposition - LaunchedEffect once`() = runComposeUiTest {
        val log = EffectLog()
        var price by mutableStateOf("100.00")
        setContent { PriceLabel("ACME", price, log) }
        waitForIdle()
        repeat(3) { i -> price = "101.0$i"; waitForIdle() }     // valores distintos: un valor igual no recompone
        assertEquals(4, log.inBody)
        assertEquals(1, log.inLaunchedEffect)
    }

    @Test
    fun `the view model state follows the price feed`() = runBlocking {
        val feed = PriceFeed(samplePrices)
        val viewModel = PortfolioViewModel(samplePositions, feed)
        assertEquals(3, viewModel.state.first { it.rows.isNotEmpty() }.rows.size)
        feed.set("KAPA", Cents(26_000))
        assertEquals(1, viewModel.state.first { s -> s.rows.any { it.row.symbol == "KAPA" && it.change > 0 } }.rows.single { it.row.symbol == "KAPA" }.change)
    }
}
