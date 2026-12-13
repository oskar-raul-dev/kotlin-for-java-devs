package dev.raul.oskar.learning.kotlin.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.raul.oskar.learning.kotlin.cases.referencePrices

/**
 * La pantalla de la cuenta. Lo que muestra cada trampa del temario:
 *  - [draftInField] es un campo de la Activity: se pierde al rotar (la instancia nueva arranca en "");
 *  - el saldo vive en [AccountViewModel] (sobrevive a la rotación) y el ticker en su `SavedStateHandle` (sobrevive
 *    también a la muerte del proceso);
 *  - [lifecycleLog] observa el ciclo de vida.
 */
class AccountActivity : ComponentActivity() {

    var draftInField: String = ""
    val lifecycleLog = LifecycleLog()

    /** `viewModels` no se usa aquí para mostrar la fábrica: el ViewModel recibe el SavedStateHandle y el servidor. */
    lateinit var viewModel: AccountViewModel
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        lifecycle.addObserver(lifecycleLog)
        super.onCreate(savedInstanceState)
        val api = (application as BankApp).api
        setContent {
            val vm: AccountViewModel = viewModel(
                factory = viewModelFactory { initializer { AccountViewModel(createSavedStateHandle(), api, ACCOUNT) } },
            )
            viewModel = vm
            val account by vm.account.collectAsStateWithLifecycle()
            val ticker by vm.selectedTicker.collectAsStateWithLifecycle()
            MaterialTheme {
                Column(Modifier.padding(16.dp)) {
                    Text(account?.let { stringResource(R.string.balance, it.balance.toString()) } ?: stringResource(R.string.loading))
                    Text(stringResource(R.string.selected_ticker, ticker))
                    referencePrices.keys.forEach { t -> Button(onClick = { vm.select(t) }) { Text(t) } }
                }
            }
        }
    }

    companion object {
        const val ACCOUNT = "ACC-00001234-82"
    }
}
