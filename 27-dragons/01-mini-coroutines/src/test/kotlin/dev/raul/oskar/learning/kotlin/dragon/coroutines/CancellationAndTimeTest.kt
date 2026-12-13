package dev.raul.oskar.learning.kotlin.dragon.coroutines

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Cancelación cooperativa y reloj virtual. */
class CancellationAndTimeTest {

    @Test
    fun `delay uses virtual time - a long delay returns immediately`() {
        val startedAt = System.nanoTime()
        val elapsedVirtual = runMini {
            delay(60_000)
            virtualTimeMillis()
        }
        assertEquals(60_000, elapsedVirtual)
        assertTrue((System.nanoTime() - startedAt) / 1_000_000 < 2_000, "no debe esperar un minuto real")
    }

    @Test
    fun `interleaving follows the virtual clock`() {
        val log = mutableListOf<String>()
        runMini {
            launch { repeat(3) { delay(30); log += "lento@${virtualTimeMillis()}" } }
            launch { repeat(3) { delay(20); log += "rápido@${virtualTimeMillis()}" } }
        }
        assertEquals(listOf("rápido@20", "lento@30", "rápido@40", "lento@60", "rápido@60", "lento@90"), log.sortedWith(compareBy({ it.substringAfter('@').toInt() }, { it })))
    }

    @Test
    fun `a cancelled loop stops at its next suspension point and finally runs`() {
        val log = mutableListOf<String>()
        runMini {
            val job = launch {
                try {
                    repeat(1_000) { i -> log += "paso $i"; yieldNow() }
                } finally {
                    log += "limpieza"
                }
            }
            yieldNow(); yieldNow()
            job.cancel()
            job.join()
        }
        assertTrue(log.size < 10, "$log")
        assertEquals("limpieza", log.last())
    }

    @Test
    fun `a cancelled sleeper wakes up with MiniCancellationException`() {
        var caught: Throwable? = null
        runMini {
            val job = launch {
                try { delay(10_000) } catch (e: MiniCancellationException) { caught = e; throw e }
            }
            delay(5)
            job.cancel()
        }
        assertTrue(caught is MiniCancellationException)
    }
}
