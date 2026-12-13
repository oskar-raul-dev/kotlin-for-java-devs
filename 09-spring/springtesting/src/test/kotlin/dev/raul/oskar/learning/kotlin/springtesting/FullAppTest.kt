package dev.raul.oskar.learning.kotlin.springtesting

import dev.raul.oskar.learning.kotlin.boot.Account
import dev.raul.oskar.learning.kotlin.boot.BankApp
import dev.raul.oskar.learning.kotlin.boot.TransferResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.test.web.servlet.client.expectBody
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * La aplicación completa, por HTTP simulado. `RestTestClient` (Spring 7) es el cliente fluido de pruebas para MVC
 * (antes había que traer WebFlux para usar `WebTestClient`); `expectBody<T>()` es su extensión de Kotlin con `reified`.
 */
@SpringBootTest(classes = [BankApp::class])
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class FullAppTest {

    @Autowired lateinit var mvc: MockMvc

    private val client by lazy { RestTestClient.bindTo(mvc).build() }

    @Test
    fun `RestTestClient with reified expectBody against the full app`() {
        val response = client.post().uri("/transfers")
            .contentType(MediaType.APPLICATION_JSON)
            .body("""{"from":"ACC-00001234-82","to":"ACC-00005678-39","amount":100.00,"currency":"USD"}""")
            .exchange()
            .expectStatus().isCreated
            .expectBody<TransferResponse>()
            .returnResult().responseBody!!
        assertEquals(BigDecimal("100.00"), response.amount)
        val account = client.get().uri("/accounts/ACC-00005678-39").exchange()
            .expectStatus().isOk
            .expectBody<Account>().returnResult().responseBody!!
        assertEquals(BigDecimal("350.00"), account.balance)
    }

    @Test
    fun `problem responses are checked with the same client`() {
        client.get().uri("/accounts/ACC-00000000-00").exchange()
            .expectStatus().isNotFound
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody().jsonPath("$.title").isEqualTo("account-not-found")
    }
}
