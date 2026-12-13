package dev.raul.oskar.learning.kotlin.androidtesting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.raul.oskar.learning.kotlin.cases.BankApi
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi

/** La app del cliente (Compose). El servidor es un campo estático para que las pruebas lo cambien antes de lanzar. */
class BalanceActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: BalanceViewModel = viewModel(factory = viewModelFactory { initializer { BalanceViewModel(api, ACCOUNT) } })
            val ui by vm.ui.collectAsStateWithLifecycle()
            MaterialTheme { BalanceScreen(ui, vm::refresh) }
        }
    }

    companion object {
        const val ACCOUNT = "ACC-00001234-82"
        var api: BankApi = FakeBankApi()
    }
}
