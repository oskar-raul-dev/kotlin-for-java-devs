package dev.raul.oskar.learning.kotlin.androidtesting

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.TransferRequest
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.shadows.ShadowLooper
import kotlin.test.assertEquals

/**
 * Nivel 2, Robolectric: Activities, recursos y vistas en la JVM. Aquí, la pantalla de vistas clásicas con ViewBinding:
 * la verificación del ⚡ de `20 · android14` (la versión nueva compila y pasa una prueba de Robolectric).
 */
@RunWith(AndroidJUnit4::class)
class RobolectricLevelTest {

    @Before
    fun server() {
        BalanceActivity.api = FakeBankApi()
    }

    @Test
    fun `the ViewBinding screen shows the balance and refreshes on click`() {
        ActivityScenario.launch(BalanceViewActivity::class.java).onActivity { activity ->
            ShadowLooper.idleMainLooper()
            assertEquals("1000.00 USD", activity.binding.balance.text.toString())
            runBlocking { BalanceActivity.api.transfer(TransferRequest(BalanceActivity.ACCOUNT, "ACC-00005678-39", Money.of("1.00"), "k-1")) }
            activity.binding.refresh.performClick()
            ShadowLooper.idleMainLooper()
            assertEquals("999.00 USD", activity.binding.balance.text.toString())
        }
    }
}
