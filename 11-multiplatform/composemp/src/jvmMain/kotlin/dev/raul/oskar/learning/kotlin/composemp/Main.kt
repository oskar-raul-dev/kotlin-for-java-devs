package dev.raul.oskar.learning.kotlin.composemp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.raul.oskar.learning.kotlin.kmp.Cents
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.MainScope
import kotlin.random.Random

/** `./gradlew -p 11-multiplatform :composemp:run`: la ventana de escritorio, con precios que cambian cada segundo. */
fun main() {
    val feed = PriceFeed(samplePrices)
    val viewModel = PortfolioViewModel(samplePositions, feed)
    MainScope().launch {
        val random = Random(7)
        while (true) {
            delay(1_000)
            val symbol = samplePrices.keys.random(random)
            val now = feed.prices.value.getValue(symbol)
            feed.set(symbol, Cents(now.value + random.nextLong(-20, 21)))
        }
    }
    application {
        Window(onCloseRequest = ::exitApplication, title = "Portafolio") { App(viewModel) }
    }
}
