package dev.raul.oskar.learning.kotlin.androidtesting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.raul.oskar.learning.kotlin.cases.BankApi
import dev.raul.oskar.learning.kotlin.cases.Money
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

/** El estado de la pantalla de saldo. */
sealed interface BalanceUi {
    data object Loading : BalanceUi
    data class Ready(val balance: Money) : BalanceUi
    data object Offline : BalanceUi
}

/** El `ViewModel` de la app del cliente que se prueba en los cuatro niveles. */
class BalanceViewModel(private val api: BankApi, private val accountId: String) : ViewModel() {
    private val _ui = MutableStateFlow<BalanceUi>(BalanceUi.Loading)
    val ui: StateFlow<BalanceUi> = _ui.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _ui.value = try {
                BalanceUi.Ready(api.account(accountId).balance)
            } catch (e: IOException) {
                BalanceUi.Offline
            }
        }
    }
}
