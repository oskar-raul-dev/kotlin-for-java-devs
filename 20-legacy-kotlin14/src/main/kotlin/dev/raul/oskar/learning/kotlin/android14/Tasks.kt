package dev.raul.oskar.learning.kotlin.android14

import java.util.concurrent.Executor

/**
 * `AsyncTask` (deprecado en Android 11): trabajo en segundo plano y resultado "en el hilo de UI". El problema de
 * diseño: la tarea no sabe nada del ciclo de vida de la pantalla, así que entrega su resultado a una `Activity`
 * destruida (después de una rotación) y, mientras tanto, la retiene en memoria.
 */
abstract class LegacyAsyncTask<R>(private val background: Executor, private val ui: Executor) {
    protected abstract fun doInBackground(): R
    protected abstract fun onPostExecute(result: R)

    fun execute() {
        background.execute {
            val result = doInBackground()
            ui.execute { onPostExecute(result) }
        }
    }
}

/** Una pantalla con su ciclo de vida mínimo: entre `onCreate` y `onDestroy` está viva. */
class BalanceScreen {
    var destroyed = false
        private set
    val shown = mutableListOf<String>()

    fun onDestroy() {
        destroyed = true
    }

    /** Lo que hacía el código de 2020 en `onPostExecute`: tocar la UI sin preguntar si sigue viva. */
    fun render(balance: String) {
        shown += if (destroyed) "¡$balance en una pantalla destruida!" else balance
    }
}

/** La tarea de saldo como se escribía: una clase interna con referencia implícita a la pantalla. */
class LoadBalanceTask(
    private val screen: BalanceScreen,
    private val fetch: () -> String,
    background: Executor,
    ui: Executor,
) : LegacyAsyncTask<String>(background, ui) {
    override fun doInBackground(): String = fetch()
    override fun onPostExecute(result: String) = screen.render(result)
}
