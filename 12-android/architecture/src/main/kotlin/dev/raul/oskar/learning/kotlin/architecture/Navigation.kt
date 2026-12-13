package dev.raul.oskar.learning.kotlin.architecture

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import dev.raul.oskar.learning.kotlin.cases.BankApi
import kotlinx.serialization.Serializable

// Navigation Compose con rutas tipadas: cada destino es una clase @Serializable y sus argumentos son propiedades. Se
// pasan ids, no objetos: los argumentos viajan en un Bundle, que tiene un límite de tamaño.

@Serializable
data object AccountsRoute

@Serializable
data class MovementsRoute(val accountId: String)

/** El grafo: la lista de cuentas y los movimientos de la elegida. El `ViewModel` de cada destino vive con su entrada. */
@Composable
fun BankNavHost(nav: NavHostController, api: BankApi, accounts: List<String>) {
    NavHost(nav, startDestination = AccountsRoute) {
        composable<AccountsRoute> {
            Column(Modifier.testTag("accounts")) {
                accounts.forEach { id ->
                    Text(id, Modifier.testTag("account-$id").clickable { nav.navigate(MovementsRoute(id)) })
                }
            }
        }
        composable<MovementsRoute> { entry ->
            val route = entry.toRoute<MovementsRoute>()
            val vm: MovementsViewModel = viewModel(factory = viewModelFactory { initializer { MovementsViewModel(api, route.accountId) } })
            MovementsScreen(vm, onBack = { nav.popBackStack() })
        }
    }
}

/** La pantalla dibuja el estado y avisa los eventos; `collectAsStateWithLifecycle` deja de recolectar si no se ve. */
@Composable
fun MovementsScreen(vm: MovementsViewModel, onBack: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    Column(Modifier.testTag("movements")) {
        when (val s = ui) {
            MovementsUi.Loading -> Text("Cargando…")
            is MovementsUi.Error -> {
                Text(s.message, Modifier.testTag("error"))
                Button(onClick = vm::retry) { Text("Reintentar") }
            }
            is MovementsUi.Content -> {
                Text("${s.account.id}: ${s.account.balance}", Modifier.testTag("balance"))
                s.movements.forEach { Text("${it.entryId} ${it.direction} ${it.amount}") }
            }
        }
        Button(onClick = onBack) { Text("Volver") }
    }
}
