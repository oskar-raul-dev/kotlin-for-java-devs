package dev.raul.oskar.learning.kotlin.kotlin25

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Kotlin25Test {

    @Test
    fun `runs on the 2_5 compiler and stdlib`() {
        assertTrue(KotlinVersion.CURRENT.isAtLeast(2, 5), "${KotlinVersion.CURRENT}")
    }

    // --- Estable en 2.5.0 ---

    @Test
    fun `name-based destructuring ignores the order and positional destructuring does not`() {
        val tick = Tick("ACME", 12_345, 300)
        assertEquals("ACME @ 12345", describeByName(tick))
        assertEquals("ACME @ 12345", describeByPosition(tick))   // mismo texto… con los nombres cambiados
        // describeByPosition llama "price" al ticker: la posición manda, no el nombre de la variable.
    }

    @Test
    fun `TAU is two PI`() {
        assertEquals(2 * PI, fractionOfTurn(1.0))
        assertEquals(PI / 2, fractionOfTurn(0.25))
    }

    @Test
    fun `KCallable container gives the declaring class`() {
        assertEquals("Account", ownerName(Account::id))
        assertEquals("Account", ownerName(Account::balanceCents))
    }

    // --- Experimental en 2.5.0 (con las opciones de build.gradle.kts) ---

    @Test
    fun `companion blocks and companion extensions work without a companion object`() {
        assertEquals(Money(0), Money.Zero)
        assertEquals(Money(500), Money.ofUnits(5))
        assertEquals(Money(1), Money.OneCent)
    }

    @Test
    fun `a companion block member compiles to a static method of the class`() {
        val statics = Money::class.java.declaredMethods
            .filter { java.lang.reflect.Modifier.isStatic(it.modifiers) }
            .map { it.name }
        assertTrue("getZero" in statics && "ofUnits" in statics, "$statics")
        assertFalse(Money::class.java.declaredClasses.any { it.simpleName == "Companion" })
    }

    @Test
    fun `a full value class compares by value and has no copy`() {
        val q = Quote(100, 102)
        assertEquals(Quote(100, 102), q)
        assertEquals(Quote(100, 102).hashCode(), q.hashCode())
        assertEquals(2, q.spread)
        assertFalse(Quote::class.java.methods.any { it.name == "copy" || it.name == "component1" })
    }

    @Test
    fun `a value object stands for a single value`() {
        assertEquals(Found("ACC-1"), lookup(setOf("ACC-1"), "ACC-1"))
        assertEquals(Unknown, lookup(setOf("ACC-1"), "ACC-9"))
    }

    @Test
    fun `onTrue onFalse and ifOrNull keep the Boolean`() {
        val log = mutableListOf<String>()
        val watchlist = mutableSetOf("ACME")
        assertTrue(watch(watchlist, "NVDA", log))
        assertFalse(watch(watchlist, "ACME", log))
        assertEquals(listOf("agregado NVDA", "ya estaba ACME"), log)
        assertEquals("Mercado abierto", marketBanner(open = true))
        assertNull(marketBanner(open = false))
    }

    @Test
    fun `an emoji is one code point and two chars`() {
        val text = "Pago 💸"
        assertEquals(7, text.length)
        assertEquals(6, codePoints(text).size)
        assertEquals(2, utf16Size(0x1F4B8))
        assertEquals(1, utf16Size('A'.code))
    }

    @Test
    fun `data class instances keep identity and value objects do not need it`() {
        // Dos Money iguales son dos objetos distintos (data class); el valor es lo que se compara.
        assertNotSame(Money(5), Money(5))
        assertEquals(Money(5), Money(5))
    }
}
