package dev.raul.oskar.learning.kotlin.android14

/**
 * Lo que generaba `kotlin-android-extensions` para `import kotlinx.android.synthetic.main.activity_balance.*`:
 * una propiedad de extensión por id (`balance`, `refresh`…) que busca la vista en un caché por instancia
 * (`_$_findCachedViewById`), y que en un `Fragment` se vacía en `onDestroyView` (`_$_clearFindViewByIdCache`).
 *
 * Aquí se escribe a mano para verlo funcionar (y fallar) en la JVM: ver los fragmentos de
 * `src/main/resources/android14/legacy/` para el código de 2020 tal como se leía.
 */
abstract class SyntheticHost {
    private val cache = HashMap<Int, View?>()

    /** La raíz del layout inflado; `null` antes de `onCreateView` y después de `onDestroyView`. */
    protected abstract val root: View?

    /** El método que generaba el plugin: busca en el caché y, si no está, en la vista raíz. */
    fun findCachedViewById(id: Int): View? = cache.getOrPut(id) { root?.findViewById(id) }

    /** Lo que el plugin insertaba en `onDestroyView` de un `Fragment`. */
    protected fun clearFindViewByIdCache() = cache.clear()
}

/**
 * Las propiedades sintéticas de `activity_balance` tal como las veía el código: el tipo viene del layout que se
 * importó (aquí, `TextView` para `balance`), pero la búsqueda es **por id**, en la vista que esté inflada.
 * Kotlin las veía como no nulas (platform type `TextView!`): un `null` explotaba al usarlas.
 */
val SyntheticHost.balance: TextView get() = findCachedViewById(R.id.balance) as TextView
val SyntheticHost.refresh: Button get() = findCachedViewById(R.id.refresh) as Button
val SyntheticHost.progress: ProgressBar get() = findCachedViewById(R.id.progress) as ProgressBar

/** Un `Fragment` de saldo con su ciclo de vida reducido a lo que importa aquí. */
class BalanceFragment(private val layout: () -> View = Layouts::activityBalance) : SyntheticHost() {
    private var view: View? = null
    override val root: View? get() = view

    fun onCreateView() {
        view = layout()
    }

    fun showBalance(text: String) {
        balance.text = text                              // como en 2020: sin findViewById, sin binding
    }

    /** El Fragment sigue vivo (en el back stack), pero su vista no. */
    fun onDestroyView() {
        view = null
        clearFindViewByIdCache()
    }
}
