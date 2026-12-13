package dev.raul.oskar.learning.kotlin.dragon.coroutines

/** Lo que lanza `receive` sobre un canal cerrado y vacío. */
class MiniClosedReceiveException : IllegalStateException("canal cerrado")

/**
 * Un canal entre corrutinas. Con [capacity] 0 es *rendezvous*: `send` suspende hasta que alguien recibe. Con
 * capacidad N, `send` no suspende mientras haya lugar en el buffer. Cerrado, se puede seguir recibiendo lo que quedó.
 */
class MiniChannel<T>(val capacity: Int = 0) {
    init {
        require(capacity >= 0) { "capacidad negativa: $capacity" }
    }

    suspend fun send(value: T): Unit = TODO("🐉 1: send")

    suspend fun receive(): T = TODO("🐉 1: receive")

    /** Cierra el canal: los `send` siguientes lanzan; los `receive` vacían lo que queda y después lanzan. */
    fun close(): Unit = TODO("🐉 1: close")

    val isClosedForReceive: Boolean get() = TODO("🐉 1: estado del canal")

    /** Recibe hasta que el canal se cierre y se vacíe. */
    suspend fun consumeEach(action: suspend (T) -> Unit): Unit = TODO("🐉 1: consumeEach")
}
