package dev.raul.oskar.learning.kotlin.di

import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/** `@AndroidEntryPoint`: Hilt inyecta los `@Inject lateinit var` antes de `onCreate` y da los `@HiltViewModel`. */
@AndroidEntryPoint
class TransferActivity : ComponentActivity() {

    @Inject
    lateinit var service: TransferService

    private val viewModel: TransferViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = TextView(this).also { setContentView(it) }
        lifecycleScope.launch { text.text = "Asiento ${viewModel.send("10.00")} · ${service.stamp()}" }
    }
}
