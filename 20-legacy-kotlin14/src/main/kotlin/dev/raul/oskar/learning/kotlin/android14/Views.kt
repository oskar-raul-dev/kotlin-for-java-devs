package dev.raul.oskar.learning.kotlin.android14

/**
 * Un Android de juguete para la JVM: lo justo para reproducir cómo funcionaban los *synthetics* de
 * `kotlin-android-extensions` y por qué fallaban, sin el SDK de Android (el track no compila apps: `12-android`, B7).
 *
 * Como en Android, cada vista tiene un id entero de una clase `R` generada, y `findViewById` recorre el árbol.
 */
open class View(val id: Int) {
    val children = mutableListOf<View>()

    fun add(vararg views: View): View = apply { children += views }

    /** Búsqueda en profundidad, como `View.findViewById`: la **primera** vista con ese id. */
    fun findViewById(target: Int): View? {
        if (id == target) return this
        for (child in children) child.findViewById(target)?.let { return it }
        return null
    }
}

class TextView(id: Int, var text: String = "") : View(id)
class Button(id: Int, var onClick: () -> Unit = {}) : View(id)
class ProgressBar(id: Int, var visible: Boolean = false) : View(id)

/**
 * La clase `R` que generaba el build de Android: **un solo espacio de ids para todos los layouts**. Si dos layouts
 * declaran `@+id/balance`, los dos usan el mismo entero. Es la raíz de la trampa de los synthetics con ids repetidos.
 */
object R {
    object id {
        const val root = 1
        const val balance = 2           // en activity_balance.xml es un TextView…
        const val refresh = 3
        const val progress = 4
        const val title = 5
    }
}

/** "Inflar" los layouts de la app de saldo (en Android: XML → árbol de vistas). */
object Layouts {
    /** activity_balance.xml: título, saldo (`TextView`), botón y barra de progreso. */
    fun activityBalance(): View = View(R.id.root).add(
        TextView(R.id.title, "Saldo"),
        TextView(R.id.balance),
        Button(R.id.refresh),
        ProgressBar(R.id.progress),
    )

    /** item_movement.xml: **otro** layout que también usa `@+id/balance`, pero como `ProgressBar` (un medidor). */
    fun itemMovement(): View = View(R.id.root).add(
        TextView(R.id.title, "Movimiento"),
        ProgressBar(R.id.balance),
    )
}
