package dev.raul.oskar.learning.kotlin.androidtesting

import app.cash.turbine.test
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import dev.raul.oskar.learning.kotlin.cases.Money
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals

/** Nivel 1, unidad en la JVM: el `ViewModel` sin Android. Los más rápidos (milisegundos) y los más numerosos. */
@OptIn(ExperimentalCoroutinesApi::class)
class UnitLevelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setMain() = Dispatchers.setMain(dispatcher)   // sin esto: "Module with the Main dispatcher is missing"

    @After
    fun resetMain() = Dispatchers.resetMain()

    @Test
    fun `loading then ready, and offline after a refresh without network`() = runTest(dispatcher) {
        val api = FakeBankApi()
        val vm = BalanceViewModel(api, BalanceActivity.ACCOUNT)
        vm.ui.test {
            assertEquals(BalanceUi.Loading, awaitItem())
            assertEquals(BalanceUi.Ready(Money.of("1000.00")), awaitItem())
            api.online = false
            vm.refresh()
            assertEquals(BalanceUi.Offline, awaitItem())
        }
    }
}
