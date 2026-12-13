package dev.raul.oskar.learning.kotlin.springtesting

import com.ninjasquad.springmockk.MockkBean
import dev.raul.oskar.learning.kotlin.boot.BankApp
import dev.raul.oskar.learning.kotlin.boot.BankException
import dev.raul.oskar.learning.kotlin.boot.BankProperties
import dev.raul.oskar.learning.kotlin.boot.Entry
import dev.raul.oskar.learning.kotlin.boot.InMemoryLedger
import dev.raul.oskar.learning.kotlin.boot.TransferCommand
import dev.raul.oskar.learning.kotlin.boot.TransferController
import dev.raul.oskar.learning.kotlin.boot.TransferService
import io.mockk.every
import io.mockk.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.ApplicationContext
import org.springframework.http.MediaType
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertFalse

/**
 * Un *slice*: solo la capa web (controladores, conversores, `@RestControllerAdvice`), sin servicios ni repositorios.
 * `TransferService` es un mock de MockK registrado como bean con `@MockkBean` (SpringMockK). El contexto es chico y
 * arranca rápido. `@ContextConfiguration(classes = [BankApp::class])` porque las pruebas viven en otro paquete y Spring
 * no encontraría la `@SpringBootConfiguration` subiendo por los paquetes. Y `@EnableConfigurationProperties` porque el
 * slice no corre el `@ConfigurationPropertiesScan` de `BankApp` (medido: "No qualifying bean of type BankProperties").
 */
@WebMvcTest(TransferController::class)
@ContextConfiguration(classes = [BankApp::class])
@EnableConfigurationProperties(BankProperties::class)
class WebSliceTest {

    @Autowired lateinit var mvc: MockMvc
    @Autowired lateinit var context: ApplicationContext
    @MockkBean lateinit var service: TransferService

    private val json = """{"from":"ACC-00001234-82","to":"ACC-00005678-39","amount":100.00,"currency":"USD"}"""

    @Test
    fun `the slice has the controller and a MockK mock instead of the service`() {
        every { service.transfer(any()) } returns Entry(7, "ACC-00001234-82", "ACC-00005678-39", BigDecimal("100.00"), "USD")
        mvc.post("/transfers") { contentType = MediaType.APPLICATION_JSON; content = json }.andExpect {
            status { isCreated() }
            jsonPath("$.entryId") { value(7) }
        }
        verify(exactly = 1) { service.transfer(TransferCommand("ACC-00001234-82", "ACC-00005678-39", BigDecimal("100.00"), "USD")) }
        assertFalse(context.containsBean("inMemoryLedger"), "el slice no carga componentes que no son web")
        assertFalse(context.getBeanNamesForType(InMemoryLedger::class.java).isNotEmpty())
    }

    @Test
    fun `domain errors from the mock still go through the real ProblemHandler`() {
        every { service.transfer(any()) } throws BankException.InsufficientFunds("ACC-00001234-82", BigDecimal("1.00"))
        mvc.post("/transfers") { contentType = MediaType.APPLICATION_JSON; content = json }.andExpect {
            status { isUnprocessableContent() }
            jsonPath("$.title") { value("insufficient-funds") }
        }
    }

    @Test
    fun `validation runs in the slice, the service is never called`() {
        mvc.post("/transfers") { contentType = MediaType.APPLICATION_JSON; content = """{"from":"x"}""" }.andExpect {
            status { isBadRequest() }
        }
        verify(exactly = 0) { service.transfer(any()) }
    }
}
