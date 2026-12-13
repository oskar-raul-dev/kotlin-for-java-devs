package dev.raul.oskar.learning.kotlin.architecture

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.raul.oskar.learning.kotlin.cases.Account
import dev.raul.oskar.learning.kotlin.cases.BankApi
import dev.raul.oskar.learning.kotlin.cases.Movement
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * El estado de la pantalla de movimientos: una sola clase sellada que la vista dibuja tal cual. La vista no decide nada;
 * el `ViewModel` no conoce la vista (ni su `Context`). Flujo unidireccional: estado hacia abajo, eventos hacia arriba.
 */
sealed interface MovementsUi {
    data object Loading : MovementsUi
    data class Content(val account: Account, val movements: List<Movement>, val refreshing: Boolean = false) : MovementsUi
    data class Error(val message: String) : MovementsUi
}

/** Algo que pasa **una vez** (un aviso, una navegación): no es estado, no se repite al rotar. */
sealed interface MovementsEvent {
    data class ShowMessage(val text: String) : MovementsEvent
}

class MovementsViewModel(private val api: BankApi, private val accountId: String) : ViewModel() {

    // Mutable adentro, de solo lectura afuera: `asStateFlow()` envuelve el flujo y la vista no puede castearlo de vuelta.
    private val _ui = MutableStateFlow<MovementsUi>(MovementsUi.Loading)
    val ui: StateFlow<MovementsUi> = _ui.asStateFlow()

    // Los eventos de una vez van por un Channel: cada evento lo recibe un colector, una vez.
    private val _events = Channel<MovementsEvent>(Channel.BUFFERED)
    val events: Flow<MovementsEvent> = _events.receiveAsFlow()

    init {
        load()
    }

    /** Evento de la vista: reintentar tras un error. */
    fun retry() {
        _ui.value = MovementsUi.Loading
        load()
    }

    /** Evento de la vista: refrescar sin perder lo que se muestra. */
    fun refresh() {
        val current = _ui.value as? MovementsUi.Content ?: return retry()
        _ui.value = current.copy(refreshing = true)
        viewModelScope.launch {
            try {
                _ui.value = MovementsUi.Content(api.account(accountId), api.movements(accountId))
            } catch (e: IOException) {
                _ui.update { (it as MovementsUi.Content).copy(refreshing = false) }
                _events.send(MovementsEvent.ShowMessage("Sin conexión: se muestran los datos anteriores"))
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            _ui.value = try {
                MovementsUi.Content(api.account(accountId), api.movements(accountId))
            } catch (e: IOException) {
                MovementsUi.Error("Sin conexión")
            }
        }
    }
}
