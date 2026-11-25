package dev.raul.oskar.learning.kotlin.delegation

import dev.raul.oskar.learning.kotlin.oop.AccountStatus
import java.math.BigDecimal
import kotlin.properties.Delegates

/**
 * `by lazy`: el doble chequeo con `volatile` de Java en una línea. El modo por defecto es `SYNCHRONIZED` (un solo
 * hilo calcula, los demás esperan); `PUBLICATION` deja que varios calculen y gana el primero; `NONE` no sincroniza.
 * Si el cálculo lanza, no se guarda nada: el siguiente acceso vuelve a intentar.
 */
class RateCache(private val loader: () -> Map<String, BigDecimal>) {
    @Volatile
    var loads = 0
        private set

    val rates: Map<String, BigDecimal> by lazy {
        loads++
        loader()
    }

    /** Sin sincronización: más barato, solo para un único hilo (o si calcular dos veces no importa). */
    val currencies: Set<String> by lazy(LazyThreadSafetyMode.NONE) { rates.keys.toSortedSet() }
}

/**
 * Límites de una cuenta leídos de un `Map` con `by map`: la clave es el nombre de la propiedad. Se busca en CADA
 * acceso; si falta, `NoSuchElementException`, y con `Map<String, Any?>` el tipo se comprueba recién al leer
 * (`ClassCastException` tardía). Con los números es peor: la lectura pasa por `Number`, así que un `5.9` leído como
 * `Long` da `5` sin error (medido). `daily` es un `vetoable`: un límite diario negativo se rechaza y no cambia nada.
 */
class AccountLimits(source: Map<String, Any?>) {
    val currency: String by source
    val perTransfer: Long by source

    var daily: Long by Delegates.vetoable(source.getValue("daily") as Long) { _, _, new -> new >= 0 }
}

/**
 * Historial de estados con `observable` (avisa DESPUÉS del cambio) y un campo de respaldo explícito [2.4]: adentro
 * `history` es la `MutableList`, afuera solo una `List`. Antes de 2.4 era la pareja `_history`/`history`.
 */
class Account(val id: String) {
    val history: List<Pair<AccountStatus, AccountStatus>>
        field = mutableListOf()

    var status: AccountStatus by Delegates.observable(AccountStatus.OPEN) { _, old, new ->
        if (old != new) history.add(old to new)
    }

    /** Delegar en otra propiedad: el nombre viejo sigue funcionando mientras los llamadores migran. */
    @Deprecated("usar status", ReplaceWith("status"))
    var state: AccountStatus by this::status
}

/**
 * `lateinit` y `Delegates.notNull()` fallan en runtime, no en compilación. `lateinit` no admite tipos primitivos
 * ("'lateinit' modifier is not allowed on properties of primitive types", medido): para un `Int` está `notNull()`.
 */
class TransferJob {
    lateinit var reference: String
    var attempts: Int by Delegates.notNull()

    fun hasReference(): Boolean = this::reference.isInitialized
}
