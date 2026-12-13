package dev.raul.oskar.learning.kotlin.di

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.raul.oskar.learning.kotlin.cases.Money
import javax.inject.Inject

/**
 * El `ViewModel` de la pantalla, inyectado por Hilt (`@HiltViewModel`) o construido por Koin (`viewModel { … }`): el
 * mismo código. Recibe el servicio, no la `Activity` ni su `Context`.
 */
@HiltViewModel
class TransferViewModel @Inject constructor(private val service: TransferService) : ViewModel() {
    suspend fun send(amount: String): Long = service.send("ACC-00001234-82", "ACC-00005678-39", Money.of(amount))
}
