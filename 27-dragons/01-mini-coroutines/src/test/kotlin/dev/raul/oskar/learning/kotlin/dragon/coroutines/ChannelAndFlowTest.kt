package dev.raul.oskar.learning.kotlin.dragon.coroutines

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** `MiniChannel` (rendezvous y con buffer) y `MiniFlow` (frío). */
class ChannelAndFlowTest {

    @Test
    fun `a rendezvous send waits for the receiver`() {
        val log = mutableListOf<String>()
        runMini {
            val channel = MiniChannel<Int>()
            launch { log += "envía"; channel.send(1); log += "entregado" }
            delay(100)
            log += "recibe"
            assertEquals(1, channel.receive())
            yieldNow()
        }
        assertEquals(listOf("envía", "recibe", "entregado"), log)
    }

    @Test
    fun `a buffered send does not wait until the buffer is full`() {
        val log = mutableListOf<String>()
        runMini {
            val channel = MiniChannel<Int>(capacity = 2)
            launch { (1..3).forEach { channel.send(it); log += "enviado $it" } }
            delay(100)
            assertEquals(listOf("enviado 1", "enviado 2"), log)   // el tercero espera lugar
            assertEquals(1, channel.receive())
            yieldNow()
            assertEquals("enviado 3", log.last())
        }
    }

    @Test
    fun `a closed channel drains and then fails`() {
        runMini {
            val channel = MiniChannel<String>(capacity = 2)
            channel.send("ACME"); channel.send("ORBX"); channel.close()
            val received = mutableListOf<String>()
            channel.consumeEach { received += it }
            assertEquals(listOf("ACME", "ORBX"), received)
            assertTrue(channel.isClosedForReceive)
            assertFailsWith<MiniClosedReceiveException> { channel.receive() }
        }
    }

    @Test
    fun `a flow is cold - nothing runs until collect and each collect runs again`() {
        var runs = 0
        val flow = miniFlow { runs++; emit(1); emit(2) }
        assertEquals(0, runs)
        runMini {
            assertEquals(listOf(1, 2), flow.toList())
            assertEquals(listOf(10, 20), flow.map { it * 10 }.toList())
        }
        assertEquals(2, runs)
    }

    @Test
    fun `take stops the producer`() {
        var emitted = 0
        val ticks = miniFlow { repeat(1_000) { emitted++; emit(it) } }
        runMini { assertEquals(listOf(0, 1, 2), ticks.filter { true }.take(3).toList()) }
        assertTrue(emitted <= 4, "el productor siguió: $emitted")
    }
}
