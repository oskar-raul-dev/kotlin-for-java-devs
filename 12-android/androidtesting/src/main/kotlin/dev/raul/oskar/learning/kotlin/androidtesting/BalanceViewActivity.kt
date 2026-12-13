package dev.raul.oskar.learning.kotlin.androidtesting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import dev.raul.oskar.learning.kotlin.androidtesting.databinding.ActivityBalanceBinding
import kotlinx.coroutines.launch

/**
 * La misma pantalla con vistas clásicas y ViewBinding: así queda la versión nueva de la pantalla con *synthetics* de
 * `20 · android14`. Con synthetics, `balance.text = …` funcionaba sin declarar nada (y fallaba en runtime si el id no
 * existía en ese layout); con ViewBinding, `binding.balance` es una propiedad tipada generada desde el XML.
 */
class BalanceViewActivity : ComponentActivity() {
    lateinit var binding: ActivityBalanceBinding
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBalanceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.refresh.setOnClickListener { load() }
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            binding.balance.text = BalanceActivity.api.account(BalanceActivity.ACCOUNT).balance.toString()
        }
    }
}
