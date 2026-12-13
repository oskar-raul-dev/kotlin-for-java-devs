package dev.raul.oskar.learning.kotlin.web

import kotlin.test.Test
import kotlin.test.assertEquals

/** Lo que solo existe en Kotlin/JS: `jsTypeOf`, `dynamic` y la representación de Long. */
class JsOnlyTest {

    @Test
    fun `a Kotlin Long is not a JavaScript number`() {
        val int: Int = 42
        val long: Long = 42L
        assertEquals("number", jsTypeOf(int))
        // Medido con Kotlin 2.4.21 (target ES5 por defecto): el Long se emula con un objeto, no es un `number`.
        assertEquals("object", jsTypeOf(long))
    }

    @Test
    fun `dynamic compiles a typo and fails only at run time`() {
        val tick: dynamic = js("({ symbol: 'ACME', price: 100.12 })")
        assertEquals("ACME", readDynamic(tick, "symbol"))
        assertEquals(undefined, readDynamic(tick, "prise"))            // el error de nombre no lo vio el compilador
    }
}
