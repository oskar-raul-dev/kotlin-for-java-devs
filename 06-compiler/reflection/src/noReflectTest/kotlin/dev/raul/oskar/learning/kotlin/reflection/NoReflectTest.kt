package dev.raul.oskar.learning.kotlin.reflection

import kotlin.jvm.KotlinReflectionNotSupportedError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Esta suite corre **sin** `kotlin-reflect` en el classpath (ver reflection/build.gradle.kts): solo la stdlib. Mide qué
 * funciona igual y qué compila pero falla en runtime. La clase se declara aquí porque la suite no ve el código de la
 * lección (que trae kotlin-reflect).
 */
class NoReflectTest {

    data class Quote(val symbol: String, val priceCents: Long)

    @Test
    fun `kotlin-reflect really is absent`() {
        assertFailsWith<ClassNotFoundException> { Class.forName("kotlin.reflect.full.KClasses") }
    }

    @Test
    fun `class names work with the stdlib alone`() {
        assertEquals("Quote", Quote::class.simpleName)
        assertEquals("dev.raul.oskar.learning.kotlin.reflection.NoReflectTest.Quote", Quote::class.qualifiedName)
        assertEquals(Quote::class.java, Quote::class.java)
    }

    @Test
    fun `property references can be read without kotlin-reflect`() {
        val quote = Quote("KTLN", 18_234)
        assertEquals("priceCents", Quote::priceCents.name)
        assertEquals(18_234L, Quote::priceCents.get(quote))
        assertEquals(listOf(18_234L), listOf(quote).map(Quote::priceCents))
    }

    @Test
    fun `members compile but throw at runtime`() {
        // Medido: compila con un aviso ("Call uses reflection API which is not found in compilation classpath"),
        // que se deja a propósito: es la única pista antes de que falle en runtime.
        val error = assertFailsWith<KotlinReflectionNotSupportedError> { Quote::class.members }
        assertTrue(error.message!!.contains("kotlin-reflect"), error.message)
    }

    @Test
    fun `java reflection keeps working on a kotlin class`() {
        assertEquals(listOf("priceCents", "symbol"), Quote::class.java.declaredFields.map { it.name }.sorted())
    }
}
