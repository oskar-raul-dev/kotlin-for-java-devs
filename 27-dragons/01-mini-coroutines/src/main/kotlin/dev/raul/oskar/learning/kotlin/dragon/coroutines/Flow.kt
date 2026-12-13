package dev.raul.oskar.learning.kotlin.dragon.coroutines

/** Recibe los valores de un flujo. */
fun interface MiniFlowCollector<T> {
    suspend fun emit(value: T)
}

/** Un flujo **frío**: no corre nada hasta `collect`, y cada `collect` vuelve a correr el productor. */
interface MiniFlow<T> {
    suspend fun collect(collector: MiniFlowCollector<T>)
}

fun <T> miniFlow(block: suspend MiniFlowCollector<T>.() -> Unit): MiniFlow<T> = TODO("🐉 1: el constructor de flujos")

fun <T, R> MiniFlow<T>.map(transform: suspend (T) -> R): MiniFlow<R> = TODO("🐉 1: map")

fun <T> MiniFlow<T>.filter(predicate: suspend (T) -> Boolean): MiniFlow<T> = TODO("🐉 1: filter")

/** Corta el flujo después de [count] valores: el productor deja de correr (sin seguir emitiendo en el vacío). */
fun <T> MiniFlow<T>.take(count: Int): MiniFlow<T> = TODO("🐉 1: take")

suspend fun <T> MiniFlow<T>.toList(): List<T> = TODO("🐉 1: toList")

/** Un flujo que recibe de un canal hasta que se cierra (el puente canal → flujo del feed). */
fun <T> MiniChannel<T>.asMiniFlow(): MiniFlow<T> = TODO("🐉 1: canal como flujo")
