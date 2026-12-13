package dev.raul.oskar.learning.kotlin.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.SideEffect

/**
 * Cuenta recomposiciones por clave. `SideEffect` corre después de cada composición exitosa del lugar donde está: si la
 * fila se salta, no corre. Es la herramienta de las pruebas para decir "al cambiar un precio solo se recompuso su fila".
 */
class Recompositions {
    private val counts = mutableMapOf<String, Int>()

    /**
     * `@NonRestartableComposable`: sin esto, `Track` sería saltable por sí misma y, con el mismo `key`, Compose la
     * saltaría aunque la fila que la llama se recomponga: el contador diría 0 (medido al escribir la lección).
     */
    @Composable
    @NonRestartableComposable
    fun Track(key: String) {
        SideEffect { counts[key] = (counts[key] ?: 0) + 1 }
    }

    operator fun get(key: String): Int = counts[key] ?: 0
    fun reset() = counts.clear()
}
