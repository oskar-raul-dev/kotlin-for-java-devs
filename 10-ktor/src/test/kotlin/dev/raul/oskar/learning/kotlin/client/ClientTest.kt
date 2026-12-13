package dev.raul.oskar.learning.kotlin.client

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** El cliente sin red: `MockEngine` responde lo que la prueba le dice y cuenta las peticiones. */
class ClientTest {

    private val json = headersOf(HttpHeaders.ContentType, "application/json")

    @Test
    fun `a quote is deserialized with the shared model`() = runBlocking {
        val engine = MockEngine { respond("""{"ticker":"ACME","price":"101.25","seq":3}""", HttpStatusCode.OK, json) }
        marketClient(engine).use { assertEquals("101.25", QuoteClient(it).quote("ACME").price) }
    }

    @Test
    fun `server errors are retried and then thrown`() = runBlocking {
        var calls = 0
        val engine = MockEngine { calls++; respondError(HttpStatusCode.ServiceUnavailable) }
        marketClient(engine, maxRetries = 3).use { http ->
            assertFailsWith<ServerResponseException> { QuoteClient(http).quote("ACME") }
        }
        assertEquals(4, calls)                                   // 1 intento + 3 reintentos
    }

    @Test
    fun `a transient failure recovers on retry`() = runBlocking {
        var calls = 0
        val engine = MockEngine {
            calls++
            if (calls < 3) respondError(HttpStatusCode.BadGateway) else respond("""{"ticker":"ACME","price":"1.00","seq":0}""", HttpStatusCode.OK, json)
        }
        marketClient(engine).use { assertEquals("1.00", QuoteClient(it).quote("ACME").price) }
        assertEquals(3, calls)
    }

    @Test
    fun `client errors are not retried and expectSuccess makes them throw`() = runBlocking {
        var calls = 0
        val engine = MockEngine { calls++; respondError(HttpStatusCode.NotFound) }
        marketClient(engine).use { http -> assertFailsWith<ClientRequestException> { QuoteClient(http).quote("XXXX") } }
        assertEquals(1, calls)
    }

    @Test
    fun `without expectSuccess a 404 does not throw`() = runBlocking {
        val engine = MockEngine { respondError(HttpStatusCode.NotFound) }
        marketClient(engine) { expectSuccess = false }.use { http ->
            assertEquals(HttpStatusCode.NotFound, http.get("/quotes/XXXX").status)   // nadie lanzó: hay que mirar el estado
        }
    }

    @Test
    fun `a retried POST always carries the same idempotency key`() = runBlocking {
        val keys = mutableListOf<String?>()
        val engine = MockEngine { request ->
            keys += request.headers[IDEMPOTENCY_HEADER]
            if (keys.size < 3) respondError(HttpStatusCode.InternalServerError)
            else respond("""{"entryId":7,"idempotencyKey":"${request.headers[IDEMPOTENCY_HEADER]}"}""", HttpStatusCode.Created, json)
        }
        marketClient(engine).use { http ->
            val receipt = TransferClient(http).transfer(TransferRequest("ACC-00001234-82", "ACC-00005678-39", "10.00", "USD"), key = "k-42")
            assertEquals("k-42", receipt.idempotencyKey)
        }
        assertEquals<List<String?>>(listOf("k-42", "k-42", "k-42"), keys)
    }

    @Test
    fun `the request timeout fires`() = runBlocking {
        val engine = MockEngine { delay(1_000); respond("{}", HttpStatusCode.OK, json) }
        marketClient(engine, maxRetries = 0, requestTimeoutMillis = 100).use { http ->
            val start = System.nanoTime()
            assertFailsWith<HttpRequestTimeoutException> { QuoteClient(http).quote("ACME") }
            assertTrue((System.nanoTime() - start) / 1_000_000 < 900)
        }
    }

    @Test
    fun `only safe or keyed requests are retried`() {
        assertTrue(safeToRetry(io.ktor.http.HttpMethod.Get, hasIdempotencyKey = false))
        assertTrue(!safeToRetry(io.ktor.http.HttpMethod.Post, hasIdempotencyKey = false))
        assertTrue(safeToRetry(io.ktor.http.HttpMethod.Post, hasIdempotencyKey = true))
    }
}
