package dev.raul.oskar.learning.kotlin.contract

import org.junit.jupiter.api.BeforeEach
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBody
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Lo que devuelve `POST /auth/token`. */
data class TokenResponse(val token: String)

/** La vista de una cuenta, igual en los dos sabores. */
data class AccountView(val id: String, val currency: String, val balance: BigDecimal)

/** La respuesta de una transferencia. */
data class TransferView(val entryId: Long, val from: String, val to: String, val amount: BigDecimal, val currency: String)

data class FxView(val from: String, val to: String, val rate: BigDecimal)

/**
 * El contrato de la API de transferencias del Banco: lo que cualquier sabor tiene que cumplir, escrito **una vez** y
 * solo con HTTP (no conoce MVC ni WebFlux, ni JPA ni R2DBC). Cada sabor lo hereda, arranca su app en un puerto
 * aleatorio con PostgreSQL y Valkey en Testcontainers y dice cómo volver al estado inicial.
 *
 * Cuentas inventadas de la semilla (Flyway `V2__seed.sql`): ACC-00001234-82 USD 1000.00, ACC-00005678-39 USD 250.00,
 * ACC-00009012-28 EUR 500.00. Usuarios: `ana` (rol `CLIENT`) y `ops` (rol `OPS`), con la contraseña de la configuración.
 * El proveedor de tipos de cambio de las pruebas es el falso, configurado para fallar sus dos primeras llamadas.
 */
abstract class TransferApiContract {

    /** El cliente HTTP apuntado a la app que se prueba (puerto aleatorio). */
    protected abstract val client: WebTestClient

    /** Vuelve la base al estado de la semilla y vacía las cachés. */
    protected abstract fun resetState()

    @BeforeEach
    fun reset() = resetState()

    protected val ana = "ACC-00001234-82"
    protected val bea = "ACC-00005678-39"

    protected fun token(user: String = "ana", password: String = "secreto-del-curso"): String =
        client.post().uri("/auth/token").contentType(MediaType.APPLICATION_JSON)
            .bodyValue(mapOf("username" to user, "password" to password))
            .exchange().expectStatus().isOk
            .expectBody<TokenResponse>().returnResult().responseBody!!.token

    protected fun transfer(key: String?, from: String = ana, to: String = bea, amount: String = "100.00", currency: String = "USD") =
        client.post().uri("/transfers")
            .headers { h -> h.setBearerAuth(token()); key?.let { h.set("Idempotency-Key", it) } }
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"from":"$from","to":"$to","amount":$amount,"currency":"$currency"}""")
            .exchange()

    protected fun balance(account: String): BigDecimal =
        client.get().uri("/accounts/{id}", account).headers { it.setBearerAuth(token()) }
            .exchange().expectStatus().isOk
            .expectBody<AccountView>().returnResult().responseBody!!.balance

    @Test
    fun `a known user gets a token and a wrong password is rejected`() {
        assertTrue(token().count { it == '.' } == 2, "un JWT tiene tres partes")
        client.post().uri("/auth/token").contentType(MediaType.APPLICATION_JSON)
            .bodyValue(mapOf("username" to "ana", "password" to "otra")).exchange().expectStatus().isUnauthorized
    }

    @Test
    fun `the API needs a token`() {
        client.get().uri("/accounts/{id}", ana).exchange().expectStatus().isUnauthorized
    }

    @Test
    fun `an account is read with its balance`() {
        assertEquals(BigDecimal("1000.00"), balance(ana))
        client.get().uri("/accounts/ACC-00000000-00").headers { it.setBearerAuth(token()) }
            .exchange().expectStatus().isNotFound.expectBody().jsonPath("$.title").isEqualTo("account-not-found")
    }

    @Test
    fun `a transfer returns 201 and moves both balances`() {
        transfer("k-1").expectStatus().isCreated.expectBody<TransferView>().value { assertEquals(BigDecimal("100.00"), it!!.amount) }
        assertEquals(BigDecimal("900.00"), balance(ana))
        assertEquals(BigDecimal("350.00"), balance(bea))
    }

    @Test
    fun `the same idempotency key replays the same response without a second entry`() {
        val first = transfer("k-1").expectStatus().isCreated.expectBody<TransferView>().returnResult().responseBody!!
        val second = transfer("k-1").expectStatus().isCreated.expectBody<TransferView>().returnResult().responseBody!!
        assertEquals(first, second)
        assertEquals(BigDecimal("900.00"), balance(ana))                  // se movió una sola vez
    }

    @Test
    fun `the same key with another body is a 422`() {
        transfer("k-1").expectStatus().isCreated
        transfer("k-1", amount = "5.00").expectStatus().isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT)
            .expectBody().jsonPath("$.title").isEqualTo("idempotency-key-reused")
    }

    @Test
    fun `a transfer without an idempotency key is a 400`() {
        transfer(null).expectStatus().isBadRequest.expectBody().jsonPath("$.title").isEqualTo("idempotency-key-required")
    }

    @Test
    fun `an invalid transfer returns every field error`() {
        client.post().uri("/transfers")
            .headers { it.setBearerAuth(token()); it.set("Idempotency-Key", "k-bad") }
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"from":"ACC-1","to":"$bea","currency":" "}""")
            .exchange().expectStatus().isBadRequest
            .expectBody().jsonPath("$.title").isEqualTo("invalid-transfer").jsonPath("$.errors.length()").isEqualTo(3)
    }

    @Test
    fun `insufficient funds is a 422 problem with the available balance`() {
        transfer("k-1", from = bea, to = ana, amount = "300.00").expectStatus().isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT)
            .expectBody().jsonPath("$.title").isEqualTo("insufficient-funds").jsonPath("$.available").isEqualTo(250.0)
    }

    @Test
    fun `fx rates survive a provider that fails twice`() {
        client.get().uri("/fx/USD/EUR").headers { it.setBearerAuth(token()) }
            .exchange().expectStatus().isOk
            .expectBody<FxView>().value { assertEquals(BigDecimal("0.9200"), it!!.rate) }
    }

    @Test
    fun `health and the OpenAPI document are public`() {
        client.get().uri("/actuator/health").exchange().expectStatus().isOk.expectBody().jsonPath("$.status").isEqualTo("UP")
        client.get().uri("/v3/api-docs").exchange().expectStatus().isOk.expectBody().jsonPath("$.paths['/transfers']").exists()
        client.get().uri("/actuator/env").exchange().expectStatus().isUnauthorized
    }
}
