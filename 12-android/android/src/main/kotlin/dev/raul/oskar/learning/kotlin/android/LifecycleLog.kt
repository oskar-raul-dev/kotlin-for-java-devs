package dev.raul.oskar.learning.kotlin.android

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Registra los eventos del ciclo de vida de quien lo observe. En Java uno escribe `main` y el proceso vive lo que el
 * programa quiere; en Android el sistema llama a `onCreate`, `onStart`, `onResume`… cuando decide, y destruye la
 * pantalla en cada rotación. Este registro deja verlo (y probarlo) en orden.
 */
class LifecycleLog : DefaultLifecycleObserver {
    private val events = mutableListOf<String>()
    val all: List<String> get() = events.toList()

    override fun onCreate(owner: LifecycleOwner) { events += "onCreate" }
    override fun onStart(owner: LifecycleOwner) { events += "onStart" }
    override fun onResume(owner: LifecycleOwner) { events += "onResume" }
    override fun onPause(owner: LifecycleOwner) { events += "onPause" }
    override fun onStop(owner: LifecycleOwner) { events += "onStop" }
    override fun onDestroy(owner: LifecycleOwner) { events += "onDestroy" }
}
