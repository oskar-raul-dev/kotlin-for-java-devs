package dev.raul.oskar.learning.kotlin.kotlin25

import kotlin.math.TAU
import kotlin.reflect.KCallable
import kotlin.reflect.KClass

// Lo que Kotlin 2.5.0 vuelve ESTABLE (sin opciones del compilador). Cada cosa, medida con scripts/version-probes.sh.

/** Un tick del Mercado, para la desestructuración. */
data class Tick(val ticker: String, val price: Long, val volume: Long)

/**
 * Desestructuración por **nombre** (estable en 2.5; en 2.4.21: "only available since language version 2.5"). La
 * forma `(val price, val ticker) = tick` toma cada propiedad por su nombre, en cualquier orden; la de siempre,
 * `val (a, b) = tick`, sigue siendo por **posición** (`component1()`, `component2()`).
 */
fun describeByName(tick: Tick): String {
    (val price, val ticker) = tick          // el orden no importa: van por nombre
    return "$ticker @ $price"
}

/** La forma por posición, para comparar: aquí `price` recibe `component1()`, que es el ticker. */
fun describeByPosition(tick: Tick): String {
    val (price, ticker) = tick              // por posición: ¡price es el ticker y ticker es el precio!
    return "$price @ $ticker"
}

/** `TAU` (2π) llega a `kotlin.math` en 2.5.0: una vuelta completa en radianes. */
fun fractionOfTurn(fraction: Double): Double = TAU * fraction

/**
 * `KCallable.container` (2.5.0): la clase que declara una propiedad o función, sin castear a clases internas. Para
 * miembros de una clase devuelve su `KClass`; para declaraciones de nivel superior, la clase del archivo.
 */
fun ownerName(callable: KCallable<*>): String? = (callable.container as? KClass<*>)?.simpleName

class Account(val id: String, val balanceCents: Long)
