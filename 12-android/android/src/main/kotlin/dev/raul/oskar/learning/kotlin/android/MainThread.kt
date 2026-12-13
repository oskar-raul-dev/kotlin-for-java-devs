package dev.raul.oskar.learning.kotlin.android

import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Trabajo largo en el hilo principal congela la pantalla y, a los ~5 segundos, el sistema muestra un ANR ("la app no
 * responde"). Android lanza `NetworkOnMainThreadException` si se usa la red desde ahí; para el resto, la regla es propia.
 */
object MainThread {
    fun isCurrent(): Boolean = Looper.getMainLooper().isCurrentThread

    /** Falla si se llama desde el hilo principal, como haría StrictMode con una lectura de disco. */
    fun requireBackground(what: String) = check(!isCurrent()) { "$what en el hilo principal: riesgo de ANR" }
}

/** Una lectura lenta (disco, red) que se protege sola: se mueve a `Dispatchers.IO`. */
suspend fun slowRead(millis: Long = 50): String = withContext(Dispatchers.IO) {
    MainThread.requireBackground("slowRead")
    Thread.sleep(millis)
    "datos"
}
