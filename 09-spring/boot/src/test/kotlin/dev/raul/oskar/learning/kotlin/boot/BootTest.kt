package dev.raul.oskar.learning.kotlin.boot

import jakarta.validation.Validator
import jakarta.validation.constraints.NotBlank
import org.springframework.aop.support.AopUtils
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.env.YamlPropertySourceLoader
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.core.io.ByteArrayResource
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.jacksonObjectMapper
import tools.jackson.module.kotlin.readValue
import java.lang.reflect.Modifier
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)   // el ledger en memoria vuelve a su semilla
class BootTest {

    @Autowired lateinit var mvc: MockMvc
    @Autowired lateinit var properties: BankProperties
    @Autowired lateinit var service: TransferService
    @Autowired lateinit var validator: Validator

    private fun body(from: String = "ACC-00001234-82", to: String = "ACC-00005678-39", amount: String = "100.00", currency: String = "USD") =
        """{"from":"$from","to":"$to","amount":$amount,"currency":"$currency"}"""

    private fun postTransfer(json: String) = mvc.post("/transfers") {
        contentType = MediaType.APPLICATION_JSON
        content = json
    }

    @Test
    fun `configuration properties are bound by constructor from application yml`() {
        assertEquals(BigDecimal("5000.00"), properties.maxTransfer)
        assertEquals(setOf("USD", "EUR"), properties.currencies)
        assertEquals(3, properties.accounts.size)
    }

    @Test
    fun `an unquoted decimal in YAML loses its scale`() {
        val yaml = "max-transfer: 5000.00\nquoted: \"5000.00\"\n"
        val source = YamlPropertySourceLoader().load("demo", ByteArrayResource(yaml.toByteArray()))[0]
        assertEquals(5000.0, source.getProperty("max-transfer"))          // un Double: el BigDecimal sería 5000.0
        assertEquals("5000.00", source.getProperty("quoted"))
    }

    @Test
    fun `a valid transfer returns 201 and moves the balances`() {
        postTransfer(body()).andExpect {
            status { isCreated() }
            jsonPath("$.entryId") { value(1) }
            jsonPath("$.amount") { value(100.0) }
        }
        mvc.get("/accounts/ACC-00001234-82").andExpect { jsonPath("$.balance") { value(900.0) } }
        mvc.get("/accounts/ACC-00005678-39").andExpect { jsonPath("$.balance") { value(350.0) } }
    }

    @Test
    fun `an invalid request returns 400 with every field error`() {
        postTransfer("""{"from":"ACC-1","to":"ACC-00005678-39","currency":" "}""").andExpect {
            status { isBadRequest() }
            content { contentType(MediaType.APPLICATION_PROBLEM_JSON) }
            jsonPath("$.title") { value("invalid-transfer") }
            jsonPath("$.errors.length()") { value(3) }
            jsonPath("$.errors[0].field") { value("amount") }
            jsonPath("$.errors[1].field") { value("currency") }
            jsonPath("$.errors[2].field") { value("from") }
        }
    }

    @Test
    fun `insufficient funds is a 422 problem with the available balance`() {
        postTransfer(body(from = "ACC-00005678-39", to = "ACC-00001234-82", amount = "300.00")).andExpect {
            status { isUnprocessableContent() }
            jsonPath("$.type") { value("https://bank.example/problems/insufficient-funds") }
            jsonPath("$.available") { value(250.0) }
        }
    }

    @Test
    fun `the limit comes from configuration properties`() {
        postTransfer(body(amount = "5000.01")).andExpect {
            status { isUnprocessableContent() }
            jsonPath("$.limit") { value(5000.0) }
        }
    }

    @Test
    fun `an unknown account is a 404 and an unsupported currency a 400`() {
        postTransfer(body(to = "ACC-00000000-00")).andExpect { status { isNotFound() } }
        postTransfer(body(currency = "GBP")).andExpect {
            status { isBadRequest() }
            jsonPath("$.title") { value("unsupported-currency") }
        }
        mvc.get("/accounts/ACC-00000000-00").andExpect { status { isNotFound() } }
    }

    @Test
    fun `the service is an open CGLIB proxy thanks to kotlin-spring`() {
        assertTrue(AopUtils.isCglibProxy(service))
        assertFalse(Modifier.isFinal(TransferService::class.java.modifiers))
    }

    // Sin use-site target, ¿dónde queda @NotBlank? Medido con kotlinc: de 2.1.21 a 2.3.21 solo en el parámetro del
    // constructor (Hibernate Validator mira campos y getters: no valida nada, sin error); desde 2.4.21, en el
    // parámetro y en el campo. @field: es explícito y funciona igual en todas.
    data class NoTarget(@NotBlank val name: String)
    data class FieldTarget(@field:NotBlank val name: String)

    @Test
    fun `without a use-site target the annotation also reaches the field in Kotlin 2_4`() {
        assertEquals(1, validator.validate(FieldTarget(" ")).size)
        assertEquals(1, validator.validate(NoTarget(" ")).size)
        assertTrue(NoTarget::class.java.getDeclaredField("name").isAnnotationPresent(NotBlank::class.java))
    }

    // El plugin de Spring Boot compila Kotlin con -java-parameters: Jackson 3 ve los nombres de los parámetros del
    // constructor y construye la data class sin el módulo de Kotlin. Lo que no entiende es Kotlin: valores por
    // defecto y nulabilidad.
    data class Quote(val ticker: String, val currency: String = "USD")

    @Test
    fun `without the Kotlin module Jackson ignores default values`() {
        assertTrue(Quote::class.java.constructors.first { it.parameterCount == 2 }.parameters.all { it.isNamePresent })
        val json = """{"ticker":"ACME"}"""
        assertEquals(Quote("ACME", "USD"), jacksonObjectMapper().readValue<Quote>(json))
        val plain = runCatching { JsonMapper.builder().build().readValue(json, Quote::class.java) }
        assertTrue(plain.isFailure, "sin el módulo, currency llega null a un parámetro no nulo: ${plain.getOrNull()}")
    }
}
