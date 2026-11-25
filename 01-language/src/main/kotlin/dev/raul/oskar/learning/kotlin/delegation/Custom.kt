package dev.raul.oskar.learning.kotlin.delegation

import kotlin.properties.PropertyDelegateProvider
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

/**
 * Un delegado propio con operadores: cualquier clase con `getValue` (y `setValue` para `var`) sirve detrás de `by`.
 * Este anota cada cambio con el nombre de la propiedad, que llega en el `KProperty`.
 */
class Tracked<T>(private var value: T, private val log: MutableList<String>) {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): T = value

    operator fun setValue(thisRef: Any?, property: KProperty<*>, newValue: T) {
        if (newValue != value) log += "${property.name}: $value -> $newValue"
        value = newValue
    }
}

/** Un borrador de transferencia cuyas propiedades dejan rastro. */
class TransferDraft(log: MutableList<String>) {
    var to: String by Tracked("", log)
    var cents: Long by Tracked(0L, log)
}

/**
 * Banderas del Banco leídas de texto. `flag()` devuelve un [PropertyDelegateProvider]: su `provideDelegate` corre al
 * CREAR el objeto, una vez por propiedad, así que una clave que falta falla en el constructor y no en el primer
 * acceso. Devuelve un [ReadOnlyProperty] que ya tiene el valor convertido.
 */
class FeatureFlags(private val source: Map<String, String>) {
    val instantTransfers: Boolean by flag()
    val fxFallback: Boolean by flag()

    private fun flag() = PropertyDelegateProvider<FeatureFlags, ReadOnlyProperty<FeatureFlags, Boolean>> { _, property ->
        val raw = requireNotNull(source[property.name]) { "falta la clave '${property.name}'" }
        val value = raw.toBooleanStrictOrNull() ?: throw IllegalArgumentException("'${property.name}' no es booleano: $raw")
        ReadOnlyProperty { _, _ -> value }
    }
}
