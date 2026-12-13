package dev.raul.oskar.learning.kotlin.androidtesting

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Nivel 4, instrumentada: la misma prueba de `ActivityComposeLevelTest`, pero en un emulador o teléfono de verdad (otro
 * runner: `AndroidJUnitRunner`). No corre en `./gradlew test`: se corre a mano con un emulador arriba:
 *   ./gradlew -p 12-android :androidtesting:connectedDebugAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class BalanceInstrumentedTest {

    @get:Rule
    val rule = createAndroidComposeRule<BalanceActivity>()

    @Test
    fun theAppShowsTheBalanceOnADevice() {
        BalanceActivity.api = FakeBankApi()
        rule.waitUntil(timeoutMillis = 10_000) { rule.onAllNodes(hasTestTag("balance")).fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("balance").assertTextEquals("1000.00 USD")
    }
}
