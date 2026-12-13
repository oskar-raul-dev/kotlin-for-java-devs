package dev.raul.oskar.learning.kotlin.architecture

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** La trampa: expone el `MutableStateFlow`. La vista puede cambiar el estado por su cuenta y deja de haber una fuente de verdad. */
class LeakyStateViewModel : ViewModel() {
    val balance = MutableStateFlow("1000.00 USD")
}

/**
 * La otra trampa: un aviso de una vez guardado como **estado**. Al rotar, la vista nueva vuelve a leer el estado y
 * muestra el aviso otra vez. (Arreglo: un `Channel`, como en [MovementsViewModel], o que la vista confirme el consumo.)
 */
class MessageAsStateViewModel : ViewModel() {
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun transferDone() {
        _message.value = "Transferencia enviada"
    }
}
