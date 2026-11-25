@file:OptIn(ExperimentalContracts::class)

package dev.raul.oskar.learning.kotlin.inline

import dev.raul.oskar.learning.kotlin.exceptions.FxRateClient
import java.math.BigDecimal
import java.util.Currency
import java.util.concurrent.Executor
import java.util.concurrent.locks.Lock
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.time.Duration
import kotlin.time.TimeSource

// Funciones inline: el cuerpo y las lambdas se copian en el llamador. Sin objeto Function, sin invokedynamic.

/**
 * Mide un bloque. El contrato `callsInPlace(EXACTLY_ONCE)` le dice al compilador que `block` corre una sola vez
 * y ahí mismo: por eso se puede inicializar un `val` dentro (`val x: Int; measured(...) { x = 1 }`).
 */
inline fun <T> measured(onElapsed: (Duration) -> Unit, block: () -> T): T {
    contract {
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
        callsInPlace(onElapsed, InvocationKind.EXACTLY_ONCE)
    }
    val mark = TimeSource.Monotonic.markNow()
    try {
        return block()
    } finally {
        onElapsed(mark.elapsedNow())
    }
}

/**
 * Reintenta un bloque hasta `times` veces. Las dos lambdas se copian en el llamador, así que `block` puede hacer un
 * `return` no local. El mensaje final lo arma una función `internal`: una `public inline fun` solo puede usar lo que
 * el código del cliente puede ver, y `@PublishedApi` lo permite sin hacerlo público en la API.
 */
inline fun <T> retrying(
    times: Int,
    onRetry: (attempt: Int, error: Exception) -> Unit = { _, _ -> },
    block: (attempt: Int) -> T,
): T {
    require(times >= 1) { "times debe ser al menos 1: $times" }
    var last: Exception? = null
    for (attempt in 1..times) {
        try {
            return block(attempt)
        } catch (e: Exception) {
            last = e
            if (attempt < times) onRetry(attempt, e)
        }
    }
    throw IllegalStateException(retryMessage(times), last)
}

@PublishedApi
internal fun retryMessage(times: Int): String = "falló después de $times intentos"

/** El `synchronized` con un `Lock`: `unlock` en `finally` y nada de lambdas en runtime. */
inline fun <T> guarded(lock: Lock, block: () -> T): T {
    contract { callsInPlace(block, InvocationKind.EXACTLY_ONCE) }
    lock.lock()
    try {
        return block()
    } finally {
        lock.unlock()
    }
}

/**
 * `crossinline`: `fallback` se llama dentro de otro objeto (el `FxRateClient` nuevo), no en el cuerpo de la función,
 * así que no puede tener un `return` no local (¿de qué función saldría, si se ejecuta más tarde?). Sin `crossinline`
 * no compila.
 */
inline fun FxRateClient.withFallback(crossinline fallback: (from: Currency, to: Currency) -> BigDecimal): FxRateClient {
    val primary = this
    return FxRateClient { from, to ->
        try {
            primary.rate(from, to)
        } catch (e: Exception) {
            fallback(from, to)
        }
    }
}

/**
 * La trampa de `crossinline` en otro hilo: la tarea corre en el executor, fuera del `try` de quien llamó a
 * `onExecutor`. Una excepción de la tarea la ve el executor, no el llamador.
 */
inline fun onExecutor(executor: Executor, crossinline task: () -> Unit) {
    executor.execute { task() }
}

/**
 * `noinline`: `describe` se guarda en una lista, así que tiene que existir como objeto. Las demás lambdas de la
 * función siguen copiándose en el llamador.
 */
inline fun <T> audited(trail: MutableList<() -> String>, noinline describe: () -> String, block: () -> T): T {
    trail += describe
    return block()
}

/**
 * Un contrato sobre un argumento: si la función vuelve sin lanzar, `postings` no es `null` y el llamador recibe el
 * smart cast (como después de `requireNotNull`). Contratos: experimentales todavía en 2.4 (`@OptIn`).
 */
fun requireBalanced(postings: List<Posting>?) {
    contract { returns() implies (postings != null) }
    requireNotNull(postings) { "asiento sin movimientos" }
    require(postings.size >= 2) { "un asiento necesita al menos dos movimientos" }
    val sum = postings.fold(Cents.ZERO) { acc, p -> acc + p.amount }
    require(sum == Cents.ZERO) { "asiento desbalanceado: suma $sum" }
}

/**
 * Un contrato FALSO: dice que si devuelve `true` el argumento no es nulo, pero devuelve `true` siempre. El compilador
 * no lo verifica, así que el llamador recibe un smart cast mentiroso y un NPE donde el código parecía seguro.
 */
fun lyingIsPresent(value: String?): Boolean {
    contract { returns(true) implies (value != null) }
    return true
}
