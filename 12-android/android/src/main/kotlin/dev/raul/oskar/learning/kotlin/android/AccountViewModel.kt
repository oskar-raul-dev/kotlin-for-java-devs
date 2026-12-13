package dev.raul.oskar.learning.kotlin.android

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.raul.oskar.learning.kotlin.cases.Account
import dev.raul.oskar.learning.kotlin.cases.BankApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * El estado de la pantalla de la cuenta en tres lugares que sobreviven a cosas distintas:
 *  - el saldo cargado vive en el `ViewModel`: sobrevive a la rotación (el `ViewModelStore` pasa de una instancia de la
 *    Activity a la siguiente) pero NO a la muerte del proceso (se vuelve a cargar);
 *  - el ticker elegido vive en el [SavedStateHandle]: se guarda en el `Bundle` del estado y sobrevive también a la muerte
 *    del proceso. Solo caben valores chicos y serializables en un `Bundle`;
 *  - `loads` cuenta cuántas veces se pidió el saldo, para que las pruebas vean la diferencia.
 */
class AccountViewModel(private val state: SavedStateHandle, private val api: BankApi, private val accountId: String) : ViewModel() {

    private val _account = MutableStateFlow<Account?>(null)
    val account: StateFlow<Account?> = _account.asStateFlow()

    /** El ticker elegido, guardado bajo una clave en el estado: `getStateFlow` lo expone como `StateFlow`. */
    val selectedTicker: StateFlow<String> = state.getStateFlow(KEY_TICKER, "AAPL")

    var loads = 0
        private set

    init {
        // viewModelScope: corrutinas que se cancelan cuando el ViewModel muere (no con cada rotación).
        viewModelScope.launch {
            loads++
            _account.value = api.account(accountId)
        }
    }

    fun select(ticker: String) {
        state[KEY_TICKER] = ticker
    }

    companion object {
        const val KEY_TICKER = "selectedTicker"
    }
}
