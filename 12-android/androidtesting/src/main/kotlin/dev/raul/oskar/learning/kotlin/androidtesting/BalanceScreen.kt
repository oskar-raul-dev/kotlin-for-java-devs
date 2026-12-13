package dev.raul.oskar.learning.kotlin.androidtesting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/**
 * La pantalla, sin `ViewModel`: recibe el estado y el evento (se prueba sin corrutinas ni servidor). Cada pieza
 * estructural tiene su `testTag`: las pruebas no dependen del texto, que cambia con el idioma.
 */
@Composable
fun BalanceScreen(ui: BalanceUi, onRefresh: () -> Unit) {
    Column(Modifier.padding(16.dp)) {
        Text(stringResource(R.string.balance_title), Modifier.testTag("title"))
        when (ui) {
            BalanceUi.Loading -> CircularProgressIndicator(Modifier.testTag("loading"))
            is BalanceUi.Ready -> Text(ui.balance.toString(), Modifier.testTag("balance"))
            BalanceUi.Offline -> Text(stringResource(R.string.offline), Modifier.testTag("offline"))
        }
        Button(onClick = onRefresh, modifier = Modifier.testTag("refresh")) { Text(stringResource(R.string.refresh)) }
    }
}
