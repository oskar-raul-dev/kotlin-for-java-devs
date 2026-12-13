package dev.raul.oskar.learning.kotlin.architecture

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.testing.TestLifecycleOwner
import app.cash.turbine.test
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.TransferRequest
import dev.raul.oskar.learning.kotlin.cases.priceFeed
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** El `ViewModel` en la JVM pura: `runTest` + Turbine, con `Dispatchers.Main` reemplazado. */
@OptIn(ExperimentalCoroutinesApi::class)
class ArchitectureTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val ana = "ACC-00001234-82"

    @Test
    fun `the state goes Loading then Content - exactly that sequence`() = runTest(main.dispatcher) {
        val api = FakeBankApi()
        api.transfer(TransferRequest(ana, "ACC-00005678-39", Money.of("10.00"), "k-1"))
        val vm = MovementsViewModel(api, ana)
        vm.ui.test {
            assertEquals(MovementsUi.Loading, awaitItem())
            val content = assertIs<MovementsUi.Content>(awaitItem())
            assertEquals(Money.of("990.00"), content.account.balance)
            assertEquals(1, content.movements.size)
        }
    }

    @Test
    fun `offline gives Error and retry recovers`() = runTest(main.dispatcher) {
        val api = FakeBankApi().apply { online = false }
        val vm = MovementsViewModel(api, ana)
        vm.ui.test {
            assertEquals(MovementsUi.Loading, awaitItem())
            assertEquals(MovementsUi.Error("Sin conexión"), awaitItem())
            api.online = true
            vm.retry()
            assertEquals(MovementsUi.Loading, awaitItem())
            assertIs<MovementsUi.Content>(awaitItem())
        }
    }

    @Test
    fun `a failed refresh keeps the content and sends a one-time event`() = runTest(main.dispatcher) {
        val api = FakeBankApi()
        val vm = MovementsViewModel(api, ana)
        advanceUntilIdle()
        api.online = false
        vm.events.test {
            vm.refresh()
            assertEquals(MovementsEvent.ShowMessage("Sin conexión: se muestran los datos anteriores"), awaitItem())
        }
        assertEquals(false, (vm.ui.value as MovementsUi.Content).refreshing)
    }

    @Test
    fun `asStateFlow cannot be cast back - a leaked MutableStateFlow can be written by the view`() {
        val leaky = LeakyStateViewModel()
        leaky.balance.value = "0.00 USD"                                    // la "vista" cambió el estado: compila y anda
        assertEquals("0.00 USD", leaky.balance.value)
        val vm = MovementsViewModel(FakeBankApi(), ana)
        val exposed: StateFlow<MovementsUi> = vm.ui
        assertNull(exposed as? MutableStateFlow<MovementsUi>)               // el envoltorio de solo lectura no se deja castear
    }

    @Test
    fun `a one-time message stored as state comes back after rotation, a channel event does not`() = runTest(main.dispatcher) {
        val asState = MessageAsStateViewModel()
        asState.transferDone()
        val firstScreen = asState.message.value
        val afterRotation = asState.message.value                          // la vista nueva vuelve a leer el estado
        assertEquals("Transferencia enviada", firstScreen)
        assertEquals("Transferencia enviada", afterRotation)                 // el aviso se mostraría dos veces

        val api = FakeBankApi()
        val vm = MovementsViewModel(api, ana)
        advanceUntilIdle()
        api.online = false
        vm.refresh()
        advanceUntilIdle()
        vm.events.test { awaitItem(); cancelAndIgnoreRemainingEvents() }   // la primera vista lo consume
        vm.events.test { expectNoEvents(); cancelAndIgnoreRemainingEvents() } // la vista tras rotar no lo recibe otra vez
    }

    @Test
    fun `collection tied to the lifecycle stops when the screen is not visible`() = runTest(main.dispatcher) {
        // TestLifecycleOwner cambia de estado con un runBlocking sobre su dispatcher: con el StandardTestDispatcher de
        // runTest se traba (medido); con uno Unconfined sobre el mismo reloj, el cambio corre en el momento.
        val owner = TestLifecycleOwner(Lifecycle.State.STARTED, UnconfinedTestDispatcher(testScheduler))
        val seen = mutableListOf<Long>()
        val job = launch {
            priceFeed(seed = 1, count = 100, periodMillis = 1_000).flowWithLifecycle(owner.lifecycle, Lifecycle.State.STARTED).collect { seen += it.seq }
        }
        testScheduler.advanceTimeBy(3_500); runCurrent()
        owner.handleLifecycleEvent(Lifecycle.Event.ON_STOP)                // la app pasa a segundo plano
        val whileVisible = seen.size
        testScheduler.advanceTimeBy(10_000); runCurrent()
        assertEquals(whileVisible, seen.size)                              // en segundo plano no recolecta
        assertTrue(whileVisible in 3..4)
        job.cancel()
    }
}
