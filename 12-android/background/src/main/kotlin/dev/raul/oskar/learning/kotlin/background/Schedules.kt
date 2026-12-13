package dev.raul.oskar.learning.kotlin.background

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OneTimeWorkRequest
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration

/** Solo con red y sin batería baja: WorkManager espera a que se cumplan (y sobrevive al reinicio del teléfono). */
val refreshConstraints: Constraints = Constraints.Builder()
    .setRequiredNetworkType(NetworkType.CONNECTED)
    .setRequiresBatteryNotLow(true)
    .build()

/**
 * Refresco periódico. El mínimo es 15 minutos: pedir menos no falla, WorkManager lo sube a 15 en silencio (prueba
 * `the periodic minimum is 15 minutes`). Para "cada minuto" no sirve WorkManager.
 */
fun periodicRefresh(every: Duration = Duration.ofMinutes(15)): PeriodicWorkRequest =
    PeriodicWorkRequestBuilder<PriceRefreshWorker>(every)
        .setConstraints(refreshConstraints)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, Duration.ofSeconds(30))
        .addTag(TAG)
        .build()

fun refreshNow(): OneTimeWorkRequest =
    OneTimeWorkRequestBuilder<PriceRefreshWorker>()
        .setConstraints(refreshConstraints)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, Duration.ofSeconds(30))
        .build()

/**
 * Encolar con nombre único y `KEEP`: llamar a esto en cada arranque de la app no encola copias. Sin nombre único, cada
 * `enqueue` agrega otra (prueba `without a unique name every start enqueues another copy`).
 */
fun scheduleRefresh(workManager: WorkManager) =
    workManager.enqueueUniquePeriodicWork(UNIQUE_NAME, ExistingPeriodicWorkPolicy.KEEP, periodicRefresh())

const val UNIQUE_NAME = "price-refresh"
const val TAG = "market"
