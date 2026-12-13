package dev.raul.oskar.learning.kotlin.dragon.coroutines

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** El criterio del 🐉: el feed da las mismas velas con la mini librería, con kotlinx y con colecciones. */
class FeedPipelineTest {
    private val ticks = tickFeed(seed = 7, steps = 90)

    /** La misma idea con kotlinx (la referencia de comportamiento que la mini imita). */
    private fun candlesWithKotlinx(ticks: List<Tick>, windowMillis: Long): List<Candle> = runBlocking {
        val channel = Channel<Tick>(capacity = 16)
        launch { ticks.forEach { channel.send(it) }; channel.close() }
        candlesReference(channel.consumeAsFlow().toList(), windowMillis)
    }

    @Test
    fun `the reference and kotlinx agree`() {
        assertEquals(candlesReference(ticks, 15_000), candlesWithKotlinx(ticks, 15_000))
    }

    @Test
    fun `the mini pipeline gives the same candles`() {
        assertEquals(candlesReference(ticks, 15_000), candlesWithMini(ticks, 15_000))
        assertEquals(candlesReference(ticks, 60_000), candlesWithMini(ticks, 60_000))
    }

    @Test
    fun `main does not depend on kotlinx coroutines`() {
        val offenders = File("src/main").walkTopDown().filter { it.extension == "kt" }
            .filter { it.readText().contains("kotlinx.coroutines") }.map { it.name }.toList()
        assertEquals(emptyList(), offenders)
    }

    @Test
    fun `the decompiled state machine is written down`() {
        // Parte del criterio: la máquina de estados de una función de la librería (javap -c, tutorial 04-decompile),
        // guardada y comentada en STATE-MACHINE.md junto a este proyecto.
        val notes = File("STATE-MACHINE.md")
        assertTrue(notes.exists(), "falta STATE-MACHINE.md (ver README.md)")
        assertTrue(notes.readText().contains("label"), "la máquina de estados debería mostrar el campo label")
    }
}
