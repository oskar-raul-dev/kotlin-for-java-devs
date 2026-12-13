package dev.raul.oskar.learning.kotlin.android14

/**
 * El reemplazo: ViewBinding. El build genera una clase por layout (`ActivityBalanceBinding`) con un campo **tipado**
 * por vista, sacado de **ese** layout: no hay espacio de nombres global ni casts. En un `Fragment`, el binding se
 * guarda en una propiedad nullable que se limpia en `onDestroyView`.
 */
class ActivityBalanceBinding private constructor(
    val root: View,
    val title: TextView,
    val balance: TextView,
    val refresh: Button,
    val progress: ProgressBar,
) {
    companion object {
        /** Lo que genera el plugin: busca cada vista una sola vez, al inflar, y falla ahí si falta alguna. */
        fun inflate(): ActivityBalanceBinding {
            val root = Layouts.activityBalance()
            fun <T : View> req(id: Int): T {
                @Suppress("UNCHECKED_CAST")
                return requireNotNull(root.findViewById(id) as T?) { "falta la vista $id en activity_balance" }
            }
            return ActivityBalanceBinding(root, req(R.id.title), req(R.id.balance), req(R.id.refresh), req(R.id.progress))
        }
    }
}

/** El patrón recomendado para Fragments: `_binding` nullable y `binding` con `!!` solo entre `onCreateView` y `onDestroyView`. */
class BindingBalanceFragment {
    private var _binding: ActivityBalanceBinding? = null
    private val binding get() = _binding!!

    val isViewAlive: Boolean get() = _binding != null

    fun onCreateView() {
        _binding = ActivityBalanceBinding.inflate()
    }

    fun showBalance(text: String) {
        binding.balance.text = text
    }

    /** Para código que puede llegar tarde (un callback de red): no hace nada si la vista ya no existe. */
    fun showBalanceIfAlive(text: String): Boolean {
        val b = _binding ?: return false
        b.balance.text = text
        return true
    }

    fun balanceText(): String = binding.balance.text

    fun onDestroyView() {
        _binding = null
    }
}
