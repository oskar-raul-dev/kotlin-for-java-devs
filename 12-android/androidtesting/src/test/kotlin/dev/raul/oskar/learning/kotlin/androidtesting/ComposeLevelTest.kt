package dev.raul.oskar.learning.kotlin.androidtesting

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import dev.raul.oskar.learning.kotlin.cases.Money
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertFailsWith

/** Nivel 3, UI de Compose en Robolectric: la pantalla sola (con estado a mano) y la Activity entera. */
@RunWith(AndroidJUnit4::class)
class ComposeLevelTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `each state draws its own node and the button sends the event`() {
        var refreshes = 0
        rule.setContent { BalanceScreen(BalanceUi.Ready(Money.of("12.50")), onRefresh = { refreshes++ }) }
        rule.onNodeWithTag("balance").assertTextEquals("12.50 USD")
        rule.onNodeWithTag("refresh").performClick()
        rule.runOnIdle { kotlin.test.assertEquals(1, refreshes) }
    }

    @Test
    @Config(qualifiers = "en")
    fun `a test tag survives translation and a text lookup does not`() {
        rule.setContent { BalanceScreen(BalanceUi.Offline, onRefresh = {}) }
        rule.onNodeWithTag("offline").assertIsDisplayed()                  // por estructura: anda en cualquier idioma
        rule.onNodeWithText("Offline").assertIsDisplayed()                 // en inglés…
        assertFailsWith<AssertionError> { rule.onNodeWithText("Sin conexión").assertIsDisplayed() }   // …el texto en español no está
    }
}

/** La Activity entera, con su `ViewModel` y el servidor falso: Compose espera solo a que la UI quede quieta. */
@RunWith(AndroidJUnit4::class)
class ActivityComposeLevelTest {

    @get:Rule
    val rule = createAndroidComposeRule<BalanceActivity>()

    @Test
    fun `the whole app shows the balance without sleeping`() {
        BalanceActivity.api = FakeBankApi()
        // Nada de Thread.sleep: waitUntil espera una condición (con tope) y Compose sincroniza el resto.
        rule.waitUntil(timeoutMillis = 5_000) { rule.onAllNodes(hasTestTag("balance")).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("balance").assertTextEquals("1000.00 USD")
    }
}
