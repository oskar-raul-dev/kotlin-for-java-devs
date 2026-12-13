package dev.raul.oskar.learning.kotlin.k2migration

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Los avisos de K2 no cambian lo que pasa en ejecución: estas pruebas pasarían igual con 2.4.21. */
class K2MigrationTest {

    @Test
    fun `the contract makes the double bang redundant but harmless`() {
        assertEquals(42L, nextId(Account(41, "ACC-00001234-82")))
        assertFailsWith<IllegalStateException> { nextId(Account(null, "ACC-00001234-82")) }
    }

    @Test
    fun `across modules K1 does not smart cast after the contract, so the double bang is needed`() {
        // Como en A7: la data class está en src/main y esto es src/test (otro módulo). K1 no hace smart cast de un
        // val de otro módulo y el !! es necesario (medido sin él: "Smart cast to 'Long' is impossible, because
        // 'account.id' is a public API property declared in different module"). En el mismo módulo (nextId), 1.9.22
        // ya avisa que sobra; con 2.3.21 en adelante, este también.
        val account = Account(7, "ACC-00005678-39")
        checkPresent(account.id)
        val next: Long = account.id!! + 1
        assertEquals(8L, next)
    }

    @Test
    fun `java lang Long class is the boxed class, Long class java is the primitive`() {
        assertEquals(boxedLongClass(), boxedLongClassK2Style())
        assertNotEquals<Class<*>>(Long::class.java, boxedLongClass())
        assertEquals("long", Long::class.java.name)
    }

    @Test
    fun `equals on arrays compares references`() {
        val a = intArrayOf(1, 2)
        assertFalse(sameDigits(a, intArrayOf(1, 2)))
        assertTrue(sameDigits(a, a))
        assertTrue(sameDigitsByContent(a, intArrayOf(1, 2)))
    }

    @Test
    fun `the A7 log - only the compiler substep brought compiler warnings and no test was lost`() {
        assertEquals("A7.2", compilerSubstep(A7)?.id)
        assertTrue(unsafeSubsteps(A7, baseline = 123).isEmpty())
        val broken = A7.map { if (it.id == "A7.3") it.copy(testsGreen = 120) else it }
        assertEquals(listOf("A7.3"), unsafeSubsteps(broken, baseline = 123).map { it.id })
    }
}
