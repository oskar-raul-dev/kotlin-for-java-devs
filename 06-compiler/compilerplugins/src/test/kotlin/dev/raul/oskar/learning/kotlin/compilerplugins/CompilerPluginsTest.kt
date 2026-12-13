package dev.raul.oskar.learning.kotlin.compilerplugins

import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** El efecto de cada plugin del compilador, medido en runtime sobre el bytecode que dejó. */
class CompilerPluginsTest {

    /** Compila solo porque all-open abrió la clase y su `val`: es lo que hace un proxy de Spring (y la trampa). */
    private class FakeProxy : TransferService() {
        override val name: String = "proxy"
        override fun fee(amountCents: Long): Long = 0
    }

    @Test
    fun `all-open removes final from the annotated class and its members only`() {
        assertFalse(Modifier.isFinal(TransferService::class.java.modifiers))
        assertFalse(Modifier.isFinal(TransferService::class.java.getMethod("fee", Long::class.java).modifiers))
        assertTrue(Modifier.isFinal(ReportService::class.java.modifiers))
    }

    @Test
    fun `an opened val can be overridden by a proxy and return something else`() {
        val service: TransferService = FakeProxy()
        assertEquals("proxy", service.name)
        assertEquals(0, service.fee(1_000_000))
    }

    @Test
    fun `no-arg adds a constructor that only reflection can see`() {
        assertTrue(AccountEntity::class.java.declaredConstructors.any { it.parameterCount == 0 })
        // Dos para la JVM (el de Kotlin y el agregado); desde Kotlin, `AccountEntity()` sigue sin compilar.
        assertEquals(listOf(0, 2), AccountEntity::class.java.declaredConstructors.map { it.parameterCount }.sorted())
    }

    @Test
    fun `the no-arg constructor does not run initializers, so a non-null String holds null`() {
        val entity = AccountEntity::class.java.getDeclaredConstructor().newInstance()
        val status = AccountEntity::class.java.getDeclaredField("status").apply { isAccessible = true }.get(entity)
        assertNull(status)
        // Leerlo desde Kotlin no lanza en el getter (no hay chequeo al leer una propiedad propia): el null viaja.
        assertFailsWith<NullPointerException> { entity.status.length }
    }

    @Test
    fun `serialization works without reflection, with defaults and nulls from the Kotlin model`() {
        assertFailsWith<ClassNotFoundException> { Class.forName("kotlin.reflect.full.KClasses") }   // no hay kotlin-reflect
        val request = TransferRequest("ACC-1", "ACC-2", 500)
        assertEquals("""{"from":"ACC-1","to":"ACC-2","amountCents":500}""", toJson(request))        // memo por defecto: omitido
        assertEquals(request, fromJson("""{"from":"ACC-1","to":"ACC-2","amountCents":500}"""))
        // La clase que generó el plugin al compilar:
        Class.forName("dev.raul.oskar.learning.kotlin.compilerplugins.TransferRequest\$\$serializer")
    }

    @Test
    fun `a missing required field is an error that names it`() {
        // MissingFieldException es experimental en 1.13: se captura su padre estable.
        val error = assertFailsWith<kotlinx.serialization.SerializationException> { fromJson("""{"from":"ACC-1","to":"ACC-2"}""") }
        assertContains(error.message!!, "amountCents")
    }

    @Test
    fun `power-assert draws every subexpression in the failure message`() {
        val error = assertFailsWith<IllegalArgumentException> { debit(balanceCents = 1_000, amountCents = 2_500) }
        val message = error.message!!
        assertContains(message, "require(balanceCents - amountCents >= 0)")
        assertContains(message, "-1500")
        assertContains(message, "false")
    }

    @Test
    fun `power-assert also rewrites the kotlin-test assertions listed in the build`() {
        val balances = listOf(1_000L, 250L)
        val error = assertFailsWith<AssertionError> { assertTrue(balances.sum() > 2_000) }
        assertContains(error.message!!, "balances.sum() > 2_000")
        assertContains(error.message!!, "1250")
    }
}
