package dev.raul.oskar.learning.kotlin.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.raul.oskar.learning.kotlin.cases.priceFeed
import dev.raul.oskar.learning.kotlin.cases.referencePrices

/** La demo: el feed inventado del Mercado mueve los precios cada 400 ms y la lista se actualiza. */
class PricesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var board by remember { mutableStateOf(PriceBoard.of(referencePrices)) }
            LaunchedEffect(Unit) { priceFeed(seed = 42, count = 10_000, periodMillis = 400).collect { board = board.apply(it) } }
            MaterialTheme { PricesScreen(board, feed = { priceFeed(seed = 42, count = 500) }) }
        }
    }
}
