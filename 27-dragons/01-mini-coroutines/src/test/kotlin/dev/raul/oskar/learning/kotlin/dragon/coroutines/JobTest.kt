package dev.raul.oskar.learning.kotlin.dragon.coroutines

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** La estructura de `Job`: el padre espera a sus hijos, la cancelación baja y la falla sube. */
class JobTest {

    @Test
    fun `runMini returns the block result after its children finish`() {
        val log = mutableListOf<String>()
        val result = runMini {
            launch { delay(100); log += "hijo" }
            log += "padre"
            42
        }
        assertEquals(42, result)
        assertEquals(listOf("padre", "hijo"), log)
    }

    @Test
    fun `children are listed and the parent completes after them`() {
        runMini {
            val parent = launch {
                launch { delay(10) }
                launch { delay(20) }
            }
            yieldNow()
            assertEquals(2, parent.children.size)
            parent.join()
            assertTrue(parent.isCompleted)
            assertTrue(parent.children.all { it.isCompleted })
        }
    }

    @Test
    fun `cancelling the parent cancels its children`() {
        runMini {
            val parent = launch {
                launch { delay(1_000) }
                launch { delay(1_000) }
                delay(1_000)
            }
            delay(10)
            parent.cancel()
            parent.join()
            assertTrue(parent.isCancelled)
            assertTrue(parent.children.all { it.isCancelled })
        }
    }

    @Test
    fun `a failing child cancels its siblings and the failure reaches runMini`() {
        var siblingFinished = false
        val error = assertFailsWith<IllegalArgumentException> {
            runMini {
                launch { delay(1_000); siblingFinished = true }
                launch { delay(10); throw IllegalArgumentException("tick inválido") }
            }
        }
        assertEquals("tick inválido", error.message)
        assertFalse(siblingFinished)
    }

    @Test
    fun `async returns its value and await rethrows its failure`() {
        runMini {
            val price = async { delay(50); 182 }
            assertEquals(182, price.await())
        }
        assertFailsWith<IllegalStateException> {
            runMini { async<Int> { error("sin precio") }.await() }
        }
    }
}
