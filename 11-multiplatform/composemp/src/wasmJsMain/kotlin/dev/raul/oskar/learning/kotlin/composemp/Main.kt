package dev.raul.oskar.learning.kotlin.composemp

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport

/** `./gradlew -p 11-multiplatform :composemp:wasmJsBrowserDevelopmentRun`: el mismo tablero en el navegador. */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val viewModel = PortfolioViewModel(samplePositions, PriceFeed(samplePrices))
    ComposeViewport { App(viewModel) }
}
