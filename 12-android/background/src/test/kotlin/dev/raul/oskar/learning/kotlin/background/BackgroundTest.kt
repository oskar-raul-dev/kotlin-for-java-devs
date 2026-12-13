package dev.raul.oskar.learning.kotlin.background

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.Configuration
import dev.raul.oskar.learning.kotlin.cases.referencePrices
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.time.Duration
import kotlin.test.assertEquals
import kotlin.test.assertIs

/**
 * WorkManager en la JVM: `TestListenableWorkerBuilder` corre un worker solo (su `doWork`), y `WorkManagerTestInitHelper`
 * arma un WorkManager de prueba con un `TestDriver` para cumplir restricciones y esperas a mano.
 */
@RunWith(AndroidJUnit4::class)
class BackgroundTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val store = PriceStore()
    private var failures = 0
    private val flaky = PriceSource { if (failures-- > 0) throw IOException("sin red") else referencePrices }

    @Before
    fun setUp() {
        val config = Configuration.Builder()
            .setExecutor(SynchronousExecutor())
            .setWorkerFactory(PriceWorkerFactory(flaky, store))
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
    }

    private fun worker(attempt: Int = 0, source: PriceSource = flaky) =
        TestListenableWorkerBuilder<PriceRefreshWorker>(context)
            .setWorkerFactory(PriceWorkerFactory(source, store))
            .setRunAttemptCount(attempt)
            .build()

    @Test
    fun `success saves the prices and returns output data`() = runBlocking {
        val result = worker().doWork()
        assertEquals(ListenableWorker.Result.success(androidx.work.workDataOf(PriceRefreshWorker.KEY_COUNT to referencePrices.size)), result)
        assertEquals(referencePrices, store.prices)
    }

    @Test
    fun `a transient error asks for a retry, and gives up after the last attempt`() = runBlocking {
        failures = 10
        assertIs<ListenableWorker.Result.Retry>(worker(attempt = 0).doWork())
        assertIs<ListenableWorker.Result.Failure>(worker(attempt = PriceRefreshWorker.MAX_ATTEMPTS - 1).doWork())
        Unit   // JUnit 4 exige métodos void: sin esto, runBlocking devolvería lo que devuelve assertIs (medido)
    }

    @Test
    fun `an exception that escapes doWork is a failure, not a retry`() {
        failures = 1
        val wm = WorkManager.getInstance(context)
        val request = androidx.work.OneTimeWorkRequestBuilder<ThrowingWorker>().build()
        wm.enqueue(request).result.get()
        assertEquals(WorkInfo.State.FAILED, wm.getWorkInfoById(request.id).get()!!.state)
    }

    @Test
    fun `the work waits for its constraints`() {
        val wm = WorkManager.getInstance(context)
        val request = refreshNow()
        wm.enqueue(request).result.get()
        assertEquals(WorkInfo.State.ENQUEUED, wm.getWorkInfoById(request.id).get()!!.state)     // sin red simulada: espera
        WorkManagerTestInitHelper.getTestDriver(context)!!.setAllConstraintsMet(request.id)
        assertEquals(WorkInfo.State.SUCCEEDED, wm.getWorkInfoById(request.id).get()!!.state)
        assertEquals(1, store.refreshes)
    }

    @Test
    fun `a retry goes back to ENQUEUED with its attempt count`() {
        failures = 1
        val wm = WorkManager.getInstance(context)
        val driver = WorkManagerTestInitHelper.getTestDriver(context)!!
        val request = refreshNow()
        wm.enqueue(request).result.get()
        driver.setAllConstraintsMet(request.id)
        val afterFirst = wm.getWorkInfoById(request.id).get()!!
        assertEquals(WorkInfo.State.ENQUEUED, afterFirst.state)                                  // reintento pendiente
        assertEquals(1, afterFirst.runAttemptCount)
        driver.setInitialDelayMet(request.id)                                                    // pasó la espera…
        driver.setAllConstraintsMet(request.id)                                                  // …y otra vez hay red
        assertEquals(WorkInfo.State.SUCCEEDED, wm.getWorkInfoById(request.id).get()!!.state)
    }

    @Test
    fun `the periodic minimum is 15 minutes`() {
        val asked = periodicRefresh(Duration.ofMinutes(5))
        assertEquals(Duration.ofMinutes(15).toMillis(), asked.workSpec.intervalDuration)       // lo subió en silencio
    }

    @Test
    fun `a unique name keeps a single copy across app starts`() {
        val wm = WorkManager.getInstance(context)
        repeat(3) { scheduleRefresh(wm).result.get() }                                           // tres arranques
        assertEquals(1, wm.getWorkInfosForUniqueWork(UNIQUE_NAME).get().size)
    }

    @Test
    fun `without a unique name every start enqueues another copy`() {
        val wm = WorkManager.getInstance(context)
        repeat(3) { wm.enqueue(periodicRefresh()).result.get() }
        assertEquals(3, wm.getWorkInfosByTag(TAG).get().size)
    }
}
