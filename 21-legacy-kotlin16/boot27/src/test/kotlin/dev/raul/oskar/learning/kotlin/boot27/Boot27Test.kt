package dev.raul.oskar.learning.kotlin.boot27

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.context.properties.bind.Binder
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource
import java.math.BigDecimal
import java.net.URI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Lo de Boot 2.7 que no necesita base: el enlace de propiedades, el mundo `javax` y el `Problem` hecho a mano. */
class Boot27Test {

    private val source = MapConfigurationPropertySource(mapOf("bank.max-transfer" to "5000.00", "bank.currencies" to "USD,EUR"))

    /** La misma clase sin `@ConstructorBinding`: lo que pasa en Boot 2.7 si se olvida. */
    @ConfigurationProperties("bank")
    data class Unannotated(val maxTransfer: BigDecimal, val currencies: Set<String>)

    @EnableConfigurationProperties(Unannotated::class)
    class UnannotatedConfig

    @EnableConfigurationProperties(BankProperties::class)
    class AnnotatedConfig

    private val runner = ApplicationContextRunner().withPropertyValues("bank.max-transfer=5000.00", "bank.currencies=USD,EUR")

    @Test
    fun `with ConstructorBinding an immutable data class binds`() {
        val bound = Binder(source).bind("bank", BankProperties::class.java).get()
        assertEquals(BigDecimal("5000.00"), bound.maxTransfer)
        assertEquals(setOf("USD", "EUR"), bound.currencies)
    }

    @Test
    fun `without ConstructorBinding the properties bean does not start in Boot 2_7`() {
        runner.withUserConfiguration(AnnotatedConfig::class.java).run { ctx ->
            assertEquals(BigDecimal("5000.00"), ctx.getBean(BankProperties::class.java).maxTransfer)
        }
        runner.withUserConfiguration(UnannotatedConfig::class.java).run { ctx ->
            val failure = ctx.startupFailure
            assertTrue(failure != null, "se esperaba que el contexto no arrancara")
            println("Sin @ConstructorBinding: ${generateSequence(failure) { it.cause }.last().message}")
        }
        // El Binder suelto sí la enlaza (deduce el constructor): la trampa es el bean, no el enlace (medido).
        assertTrue(Binder(source).bind("bank", Unannotated::class.java).isBound)
    }

    @Test
    fun `this is the javax world - jakarta is not on the classpath`() {
        assertTrue(runCatching { Class.forName("javax.persistence.Entity") }.isSuccess)
        assertTrue(runCatching { Class.forName("javax.validation.Validator") }.isSuccess)
        assertFailsWith<ClassNotFoundException> { Class.forName("jakarta.persistence.Entity") }
        assertFailsWith<ClassNotFoundException> { Class.forName("org.springframework.http.ProblemDetail") }
    }

    @Test
    fun `the hand written Problem serializes like ProblemDetail`() {
        val problem = Problem(URI.create("https://bank.example/problems/limit-exceeded"), "limit-exceeded", 422, "x")
        problem.extra["limit"] = BigDecimal("5000.00")
        val json = jacksonObjectMapper().writeValueAsString(problem)
        assertTrue(""""limit":5000.00""" in json, json)
        assertFalse("extra" in json, json)
    }
}
