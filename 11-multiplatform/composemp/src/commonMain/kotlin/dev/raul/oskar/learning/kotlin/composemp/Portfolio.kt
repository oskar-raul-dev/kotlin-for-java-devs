package dev.raul.oskar.learning.kotlin.composemp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.raul.oskar.learning.kotlin.composemp.generated.resources.Res
import dev.raul.oskar.learning.kotlin.composemp.generated.resources.portfolio_title
import dev.raul.oskar.learning.kotlin.composemp.generated.resources.total_value
import org.jetbrains.compose.resources.stringResource

/**
 * Cuántas veces se recompuso cada fila. Solo para la lección (y sus pruebas): muestra que Compose redibuja la fila
 * cuyo estado cambió y saltea las demás, porque `RowState` es estable (`@Immutable`) y la lista usa claves.
 */
class RecompositionCounter {
    val counts = mutableMapOf<String, Int>()
}

/** El tablero completo: título, filas y total. Lee el estado en el nivel más bajo que puede (cada fila lee la suya). */
@Composable
fun PortfolioScreen(state: PortfolioState, counter: RecompositionCounter? = null) {
    Column(Modifier.padding(16.dp)) {
        Text(stringResource(Res.string.portfolio_title), style = MaterialTheme.typography.headlineSmall)
        LazyColumn {
            items(state.rows, key = { it.row.symbol }) { row -> PortfolioRowView(row, counter) }
        }
        Text("${stringResource(Res.string.total_value)}: ${state.total}", Modifier.testTag("total"))
    }
}

@Composable
fun PortfolioRowView(state: RowState, counter: RecompositionCounter? = null) {
    SideEffect { counter?.let { it.counts[state.row.symbol] = (it.counts[state.row.symbol] ?: 0) + 1 } }
    val background = when {
        state.change > 0 -> Color(0xFFDFF5E1)
        state.change < 0 -> Color(0xFFFADBD8)
        else -> Color.Transparent
    }
    Row(
        Modifier.fillMaxWidth().background(background).padding(vertical = 4.dp).testTag("row-${state.row.symbol}"),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(state.row.symbol)
        Text("${state.row.quantity} × ${state.row.last}")
        Text(state.row.pnl.toString(), Modifier.testTag("pnl-${state.row.symbol}"))
        Text(if (state.change > 0) "▲" else if (state.change < 0) "▼" else "", Modifier.testTag("change-${state.row.symbol}"))
    }
}

/** La app: el mismo `@Composable` en escritorio, web e iOS. */
@Composable
fun App(viewModel: PortfolioViewModel) {
    MaterialTheme {
        val state by viewModel.state.collectAsState()
        PortfolioScreen(state)
    }
}
