package dev.raul.oskar.learning.kotlin.architecture

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.navigation.compose.rememberNavController
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi

class MainActivity : ComponentActivity() {
    private val api = FakeBankApi(latencyMillis = 600)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme { BankNavHost(rememberNavController(), api, listOf("ACC-00001234-82", "ACC-00005678-39")) }
        }
    }
}
