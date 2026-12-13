package dev.raul.oskar.learning.kotlin.composemp

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

/** Un registro de efectos, para contar cuántas veces corre cada uno. */
class EffectLog {
    var inBody = 0
    var inLaunchedEffect = 0
}

/**
 * La trampa del efecto lateral: lo que se escribe en el cuerpo de un `@Composable` corre en CADA recomposición (una
 * llamada de red ahí sería una por cuadro); `LaunchedEffect(key)` corre una vez por valor de la clave.
 */
@Composable
fun PriceLabel(symbol: String, price: String, log: EffectLog) {
    log.inBody++                                     // mal lugar para un efecto: corre en cada recomposición
    LaunchedEffect(symbol) { log.inLaunchedEffect++ } // una vez por símbolo
    Text("$symbol $price")
}
