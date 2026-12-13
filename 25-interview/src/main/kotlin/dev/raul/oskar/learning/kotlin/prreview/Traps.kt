package dev.raul.oskar.learning.kotlin.prreview

import java.math.BigDecimal

// Las trampas del temario que se marcan en una revisión, reducidas a lo mínimo para mostrarlas en una prueba.

/** PR 05: una `data class` con `var` usada como clave. Su `hashCode` cambia al cambiar un campo. */
data class MutableAccountRef(val id: String, var currency: String, var lastBalance: BigDecimal)

/** La corrección: la clave es inmutable (solo el id), y lo que cambia vive en otro lado. */
data class AccountKey(val id: String)

/**
 * PR 03: `lateinit` en algo que puede no inicializarse nunca. El error de diseño aparece como
 * `UninitializedPropertyAccessException` en tiempo de ejecución, lejos de la causa.
 */
class LateinitFeeConfig {
    lateinit var feePolicy: String

    fun configure(feesEnabled: Boolean) {
        if (feesEnabled) feePolicy = "estándar"
    }

    /** `::feePolicy.isInitialized` existe, pero si hace falta preguntarlo, la propiedad debía ser nullable. */
    fun describe(): String = if (::feePolicy.isInitialized) "comisión $feePolicy" else "sin comisión"
}

/** La corrección: el valor opcional es nullable y se decide al construir. */
class FeeConfig(val feePolicy: String?) {
    fun describe(): String = feePolicy?.let { "comisión $it" } ?: "sin comisión"
}
