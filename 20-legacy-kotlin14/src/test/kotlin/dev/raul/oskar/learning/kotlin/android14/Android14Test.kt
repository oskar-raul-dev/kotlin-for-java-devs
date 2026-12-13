package dev.raul.oskar.learning.kotlin.android14

import java.util.concurrent.Executor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class Android14Test {

    @Test
    fun `synthetics find a view by id through a per-instance cache`() {
        val fragment = BalanceFragment().apply { onCreateView() }
        fragment.showBalance("1,250.00 USD")
        assertEquals("1,250.00 USD", fragment.balance.text)
        assertTrue(fragment.balance === fragment.balance)        // segunda vez: del caché
    }

    @Test
    fun `after onDestroyView a synthetic view is null and the old code crashes`() {
        val fragment = BalanceFragment().apply { onCreateView() }
        fragment.onDestroyView()
        // en Android era NullPointerException; aquí el cast de null a TextView da el equivalente de Kotlin
        assertFailsWith<NullPointerException> { fragment.showBalance("1,300.00 USD") }
    }

    @Test
    fun `ids share one namespace so the same id in another layout has another type`() {
        val fragment = BalanceFragment(Layouts::itemMovement).apply { onCreateView() }
        assertFailsWith<ClassCastException> { fragment.balance }  // compila como TextView, es un ProgressBar
    }

    @Test
    fun `view binding is typed per layout and late calls can be ignored safely`() {
        val fragment = BindingBalanceFragment().apply { onCreateView() }
        fragment.showBalance("1,250.00 USD")
        assertEquals("1,250.00 USD", fragment.balanceText())
        fragment.onDestroyView()
        assertFalse(fragment.isViewAlive)
        assertFalse(fragment.showBalanceIfAlive("1,300.00 USD"))
        assertFailsWith<NullPointerException> { fragment.showBalance("x") }   // el !! del patrón, a propósito
    }

    @Test
    fun `binding finds every view once when inflating`() {
        val binding = ActivityBalanceBinding.inflate()
        assertNotNull(binding.progress)
        assertEquals("Saldo", binding.title.text)
    }

    @Test
    fun `an AsyncTask delivers its result to a destroyed screen`() {
        val pending = ArrayDeque<Runnable>()
        val background = Executor { it.run() }
        val ui = Executor { pending.addLast(it) }                  // la cola del hilo de UI
        val screen = BalanceScreen()
        LoadBalanceTask(screen, { "1,250.00 USD" }, background, ui).execute()
        screen.onDestroy()                                         // rotación: la pantalla muere antes del resultado
        while (pending.isNotEmpty()) pending.removeFirst().run()
        assertEquals(listOf("¡1,250.00 USD en una pantalla destruida!"), screen.shown)
    }
}
