package dev.raul.oskar.learning.kotlin.android

import android.Manifest
import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import dev.raul.oskar.learning.kotlin.cases.Money
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowLooper
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Robolectric corre Android en la JVM (sin emulador): crea Activities, mueve su ciclo de vida y simula la rotación.
 * Usa JUnit 4 (`@RunWith(AndroidJUnit4::class)`), no JUnit 5: es lo que soporta Robolectric.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class AndroidTest {

    @Test
    fun `the system drives the lifecycle - start, resume, then pause, stop and destroy`() {
        val scenario = ActivityScenario.launch(AccountActivity::class.java)
        var log: LifecycleLog? = null
        scenario.onActivity { log = it.lifecycleLog }
        scenario.moveToState(Lifecycle.State.DESTROYED)
        assertEquals(listOf("onCreate", "onStart", "onResume", "onPause", "onStop", "onDestroy"), log!!.all)
    }

    @Test
    fun `rotation recreates the activity - a field is lost, the ViewModel survives`() {
        val scenario = ActivityScenario.launch(AccountActivity::class.java)
        lateinit var before: AccountActivity
        lateinit var vmBefore: AccountViewModel
        scenario.onActivity {
            before = it
            it.draftInField = "ACC-00005678-39"
            vmBefore = it.viewModel
            it.viewModel.select("NVDA")
        }
        scenario.recreate()                                         // lo mismo que una rotación
        scenario.onActivity { after ->
            assertNotSame(before, after)                            // otra instancia de la Activity
            assertEquals("", after.draftInField)                    // el campo se perdió
            assertSame(vmBefore, after.viewModel)                   // el ViewModel es el mismo
            assertEquals("NVDA", after.viewModel.selectedTicker.value)
            assertEquals(1, after.viewModel.loads)                  // no volvió a pedir el saldo
        }
    }

    @Test
    fun `process death - the saved state comes back, the ViewModel memory does not`() {
        // Primera vida: elegir un ticker y guardar el estado como lo haría el sistema antes de matar el proceso.
        val first = Robolectric.buildActivity(AccountActivity::class.java).setup()
        first.get().viewModel.select("MSFT")
        first.get().draftInField = "a medio escribir"
        val saved = Bundle()
        first.saveInstanceState(saved).pause().stop().destroy()
        // Segunda vida: una Activity nueva creada desde el Bundle, con un ViewModelStore vacío (proceso nuevo).
        val second = Robolectric.buildActivity(AccountActivity::class.java).setup(saved)
        val vm = second.get().viewModel
        assertEquals("MSFT", vm.selectedTicker.value)               // SavedStateHandle: sobrevive
        assertEquals("", second.get().draftInField)                 // el campo: perdido
        assertEquals(1, vm.loads)                                   // ViewModel nuevo: volvió a cargar el saldo
    }

    @Test
    fun `SavedStateHandle restored from a map is what process death gives the ViewModel`() = runBlocking {
        val vm = AccountViewModel(SavedStateHandle(mapOf(AccountViewModel.KEY_TICKER to "GOOG")), FakeBankApi(), AccountActivity.ACCOUNT)
        assertEquals("GOOG", vm.selectedTicker.value)
        ShadowLooper.idleMainLooper()
        assertEquals(Money.of("1000.00"), vm.account.value?.balance)
    }

    @Test
    fun `keeping an activity in a singleton retains it after it is destroyed`() {
        val controller = Robolectric.buildActivity(AccountActivity::class.java).setup()
        LeakyHolder.remember(controller.get())
        SafeHolder.remember(controller.get())
        controller.pause().stop().destroy()
        val leaked = LeakyHolder.context as AccountActivity
        assertTrue(leaked.isDestroyed)                              // destruida, pero todavía referenciada: fuga
        assertSame(ApplicationProvider.getApplicationContext(), SafeHolder.context)
    }

    @Test
    fun `slow work belongs off the main thread`() {
        assertTrue(MainThread.isCurrent())                          // la prueba corre en el hilo principal de Robolectric
        assertFailsWith<IllegalStateException> { MainThread.requireBackground("leer el extracto") }
        assertEquals("datos", runBlocking { slowRead(1) })          // slowRead se mueve a Dispatchers.IO
    }

    @Test
    fun `resources come from the Context, with formatting`() {
        val context = ApplicationProvider.getApplicationContext<BankApp>()
        assertEquals("Saldo: 10.00 USD", context.getString(R.string.balance, Money.of("10.00").toString()))
    }

    @Test
    fun `dangerous permissions are denied until granted at runtime`() {
        val app = ApplicationProvider.getApplicationContext<BankApp>()
        // En un teléfono, INTERNET (permiso normal) se concede al instalar. Robolectric no modela la instalación: niega
        // todo hasta que la prueba lo concede (medido). Lo que pasa en Robolectric no es siempre lo que pasa en un dispositivo.
        assertFalse(Permissions.canUseNetwork(app))
        assertFalse(Permissions.canNotify(app))                     // peligroso: negado hasta que el usuario acepta
        shadowOf(app).grantPermissions(Manifest.permission.INTERNET, Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(Permissions.canUseNetwork(app))
        assertTrue(Permissions.canNotify(app))
    }
}
