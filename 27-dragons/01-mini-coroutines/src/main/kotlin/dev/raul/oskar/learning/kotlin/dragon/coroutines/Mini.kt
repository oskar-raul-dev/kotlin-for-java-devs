package dev.raul.oskar.learning.kotlin.dragon.coroutines

// 🐉 1 · La API de la mini librería. Todo lo marcado con TODO("🐉 1") es tuyo: solo kotlin.coroutines de la stdlib
// (createCoroutine, startCoroutine, suspendCoroutine, Continuation, CoroutineContext). Lee README.md antes de empezar.

/** Un trabajo con jerarquía padre-hijo, como `Job` de kotlinx. */
interface MiniJob {
    val isActive: Boolean
    val isCompleted: Boolean
    val isCancelled: Boolean

    /** Los hijos lanzados desde el alcance de este trabajo (en orden de lanzamiento). */
    val children: List<MiniJob>

    /** Cancela este trabajo y, en cascada, a sus hijos. Cooperativa: surte efecto en el próximo punto de suspensión. */
    fun cancel()

    /** Suspende hasta que el trabajo (y todos sus hijos) termine, normal o cancelado. */
    suspend fun join()
}

/** Un trabajo con resultado. `await` relanza la excepción del bloque si falló. */
interface MiniDeferred<T> : MiniJob {
    suspend fun await(): T
}

/**
 * El alcance donde corre una corrutina: lo que se lanza desde aquí es hijo de [job] (concurrencia estructurada). Si un
 * hijo falla con una excepción que no es de cancelación, el padre y los hermanos se cancelan y la excepción sube.
 */
interface MiniScope {
    val job: MiniJob
    fun launch(block: suspend MiniScope.() -> Unit): MiniJob
    fun <T> async(block: suspend MiniScope.() -> T): MiniDeferred<T>
}

/** Lo que se lanza dentro de una corrutina cancelada (el equivalente propio de `CancellationException`). */
open class MiniCancellationException(message: String = "cancelada") : IllegalStateException(message)

/**
 * Corre [block] en un bucle de eventos de **un solo hilo** con **reloj virtual** y vuelve cuando terminaron el bloque y
 * todos sus hijos. Un `delay(1_000)` no espera un segundo real: adelanta el reloj cuando no queda nada listo para correr.
 */
fun <T> runMini(block: suspend MiniScope.() -> T): T = TODO("🐉 1: el bucle de eventos")

/** Suspende [millis] milisegundos de reloj virtual. Si la corrutina se cancela mientras duerme, lanza enseguida. */
suspend fun delay(millis: Long): Unit = TODO("🐉 1: delay con reloj virtual")

/** Cede el turno a las demás corrutinas listas (y comprueba la cancelación). */
suspend fun yieldNow(): Unit = TODO("🐉 1: yield")

/** El instante del reloj virtual, en milisegundos desde que empezó `runMini`. */
suspend fun virtualTimeMillis(): Long = TODO("🐉 1: el reloj virtual")
