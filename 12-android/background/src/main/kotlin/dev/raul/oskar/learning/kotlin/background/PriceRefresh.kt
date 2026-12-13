package dev.raul.oskar.learning.kotlin.background

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dev.raul.oskar.learning.kotlin.cases.referencePrices
import java.io.IOException
import java.math.BigDecimal

/** De dónde saca los precios el trabajo: una interfaz para poder fallar a propósito en las pruebas. */
fun interface PriceSource {
    suspend fun latest(): Map<String, BigDecimal>
}

/** Donde quedan los precios refrescados (en la app real, Room: lección `androiddata`). */
class PriceStore {
    var prices: Map<String, BigDecimal> = emptyMap()
        private set
    var refreshes = 0
        private set

    fun save(latest: Map<String, BigDecimal>) {
        prices = latest
        refreshes++
    }
}

/**
 * Refresca los precios del Mercado en segundo plano. Un `CoroutineWorker`: `doWork` es `suspend` y corre en
 * `Dispatchers.Default`. Las tres salidas posibles:
 *  - `success(datos)`: terminó;
 *  - `retry()`: falló algo pasajero (sin red): WorkManager lo vuelve a intentar con la espera configurada;
 *  - `failure()`: no tiene sentido reintentar. Ojo: una excepción que se escapa de `doWork` cuenta como `failure()`, **no**
 *    se reintenta (ver [ThrowingWorker]).
 */
class PriceRefreshWorker(
    context: Context,
    params: WorkerParameters,
    private val source: PriceSource,
    private val store: PriceStore,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        val latest = source.latest()
        store.save(latest)
        Result.success(workDataOf(KEY_COUNT to latest.size))
    } catch (e: IOException) {
        if (runAttemptCount + 1 >= MAX_ATTEMPTS) Result.failure(workDataOf(KEY_ERROR to "sin red tras $MAX_ATTEMPTS intentos"))
        else Result.retry()
    }

    companion object {
        const val KEY_COUNT = "count"
        const val KEY_ERROR = "error"
        const val MAX_ATTEMPTS = 3
    }
}

/** La trampa: lanza en vez de devolver `retry()`. WorkManager lo da por fallado y no lo reintenta. */
class ThrowingWorker(context: Context, params: WorkerParameters, private val source: PriceSource) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        source.latest()
        return Result.success()
    }
}

/**
 * WorkManager crea los workers por reflexión (necesitan un constructor `(Context, WorkerParameters)`). Para pasarles
 * dependencias, una `WorkerFactory` propia (o `@HiltWorker`, lección `di`).
 */
class PriceWorkerFactory(private val source: PriceSource, private val store: PriceStore) : WorkerFactory() {
    override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters): ListenableWorker? =
        when (workerClassName) {
            PriceRefreshWorker::class.java.name -> PriceRefreshWorker(appContext, workerParameters, source, store)
            ThrowingWorker::class.java.name -> ThrowingWorker(appContext, workerParameters, source)
            else -> null
        }
}

/** Una fuente que funciona: los precios de referencia. */
val referenceSource = PriceSource { referencePrices }
