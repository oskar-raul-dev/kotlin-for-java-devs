package dev.raul.oskar.learning.kotlin.architecture

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** La navegación con rutas tipadas, en Robolectric: `TestNavHostController` deja ver la pila de destinos. */
@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `tapping an account navigates to its movements with a typed argument and back pops it`() {
        lateinit var nav: TestNavHostController
        rule.setContent {
            nav = TestNavHostController(LocalContext.current).apply { navigatorProvider.addNavigator(ComposeNavigator()) }
            BankNavHost(nav, FakeBankApi(), listOf("ACC-00001234-82", "ACC-00005678-39"))
        }
        rule.onNodeWithTag("account-ACC-00005678-39").performClick()
        rule.waitForIdle()
        assertTrue(nav.currentBackStackEntry?.destination?.route.orEmpty().contains("MovementsRoute"))
        assertEquals("ACC-00005678-39", nav.currentBackStackEntry?.arguments?.getString("accountId"))
        rule.onNodeWithTag("movements").assertIsDisplayed()
        rule.runOnIdle { nav.popBackStack() }
        rule.onNodeWithTag("accounts").assertIsDisplayed()
    }
}
