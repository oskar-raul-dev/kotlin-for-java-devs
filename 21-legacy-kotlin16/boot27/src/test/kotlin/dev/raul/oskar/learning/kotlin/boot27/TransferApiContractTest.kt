package dev.raul.oskar.learning.kotlin.boot27

import org.junit.jupiter.api.condition.EnabledIf
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.sql.DriverManager
import kotlin.test.Test

/**
 * El contrato HTTP de `09-spring/boot` (`BootTest`), portado a Boot 2.7: las mismas peticiones y las mismas respuestas
 * (estado, `application/problem+json`, campos). Corre contra PostgreSQL; si no responde, la clase entera queda SKIPPED
 * (`@EnabledIf` se evalúa antes de arrancar el contexto de Spring). El DSL de Kotlin de MockMvc ya existía en Spring 5.3.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@EnabledIf("dev.raul.oskar.learning.kotlin.boot27.TransferApiContractTest#postgresReachable")
class TransferApiContractTest {

    @Autowired lateinit var mvc: MockMvc

    private fun body(from: String = "ACC-00001234-82", to: String = "ACC-00005678-39", amount: String = "100.00", currency: String = "USD") =
        """{"from":"$from","to":"$to","amount":$amount,"currency":"$currency"}"""

    private fun postTransfer(json: String) = mvc.post("/transfers") {
        contentType = MediaType.APPLICATION_JSON
        content = json
    }

    @Test
    fun `a valid transfer returns 201 and moves the balances`() {
        postTransfer(body()).andExpect {
            status { isCreated() }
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
            status { isUnprocessableEntity() }
            jsonPath("$.type") { value("https://bank.example/problems/insufficient-funds") }
            jsonPath("$.available") { value(250.0) }
        }
    }

    @Test
    fun `the limit comes from configuration properties`() {
        postTransfer(body(amount = "5000.01")).andExpect {
            status { isUnprocessableEntity() }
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

    companion object {
        /** `PG_URL` como en la app: en nativo, localhost:25432; en el contenedor k16, host.docker.internal. */
        @JvmStatic
        fun postgresReachable(): Boolean = try {
            DriverManager.getConnection(
                System.getenv("PG_URL") ?: "jdbc:postgresql://localhost:25432/learning",
                System.getenv("PG_USER") ?: "learning",
                System.getenv("PG_PASSWORD") ?: "learning",
            ).use { it.isValid(2) }
        } catch (e: Exception) {
            false
        }
    }
}
