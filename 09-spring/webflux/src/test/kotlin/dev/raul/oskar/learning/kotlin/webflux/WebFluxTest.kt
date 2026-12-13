package dev.raul.oskar.learning.kotlin.webflux

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient
import org.springframework.boot.web.context.reactive.ReactiveWebApplicationContext
import org.springframework.context.ApplicationContext
import org.springframework.http.MediaType
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBody
import org.springframework.test.web.reactive.server.returnResult
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/**
 * Contra el servidor de verdad (Netty en un puerto aleatorio): `WebTestClient` habla HTTP real, así se ve el *streaming*.
 * `runBlocking` y no `runTest` cuando se cruza a Reactor: sus hilos no conocen el reloj virtual.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class WebFluxTest {

    @Autowired lateinit var client: WebTestClient
    @Autowired lateinit var context: ApplicationContext
    @LocalServerPort var port: Int = 0

    @Test
    fun `only the WebFlux starter means a reactive application`() {
        assertTrue(context is ReactiveWebApplicationContext)
    }

    @Test
    fun `a suspend controller transfers and reads balances`() {
        client.post().uri("/transfers").contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"from":"ACC-00001234-82","to":"ACC-00005678-39","amount":100.00}""")
            .exchange().expectStatus().isCreated
            .expectBody<Entry>().isEqualTo(Entry(1, "ACC-00001234-82", "ACC-00005678-39", BigDecimal("100.00")))
        client.get().uri("/accounts/ACC-00005678-39").exchange()
            .expectBody<Account>().value { assertEquals(BigDecimal("350.00"), it!!.balance) }
    }

    @Test
    fun `exceptions from suspend handlers become problem details`() {
        client.get().uri("/accounts/ACC-00000000-00").exchange()
            .expectStatus().isNotFound.expectBody().jsonPath("$.title").isEqualTo("account-not-found")
        client.post().uri("/transfers").contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"from":"ACC-00005678-39","to":"ACC-00001234-82","amount":300.00}""")
            .exchange().expectStatus().isEqualTo(422)
    }

    @Test
    fun `a Flow with text event stream arrives element by element`() = runBlocking {
        val expected = PriceFeed().ticks("ACME", 3).toList()
        val received = client.get().uri("/prices/ACME?count=20").accept(MediaType.TEXT_EVENT_STREAM).exchange()
            .expectStatus().isOk
            .returnResult<Tick>().responseBody.asFlow().take(3).toList()
        assertEquals(expected, received)                                 // y no esperó a los 20 (~1 s)
    }

    @Test
    fun `the first SSE event comes long before the whole Flow ends`() {
        val start = System.nanoTime()
        val first = client.get().uri("/prices/NUBE?count=20").accept(MediaType.TEXT_EVENT_STREAM).exchange()
            .returnResult<Tick>().responseBody.blockFirst()!!
        val firstMillis = (System.nanoTime() - start) / 1_000_000
        assertEquals(0, first.seq)
        assertTrue(firstMillis < 700, "el primer evento tardó $firstMillis ms; el flow entero tarda ~1000 ms")
    }

    @Test
    fun `the same Flow as JSON is collected entirely before responding`() {
        client.get().uri("/prices/ACME/all?count=4").accept(MediaType.APPLICATION_JSON).exchange()
            .expectStatus().isOk
            .expectBody().jsonPath("$.length()").isEqualTo(4)
    }

    @Test
    fun `handlers run on the Netty event loop and withContext moves to IO`() {
        client.get().uri("/threads").exchange().expectBody<Map<String, String>>().value { threads ->
            // Medido en Boot 4.2: el event loop de Netty se llama "webflux-http-nio-N" (antes, "reactor-http-nio-N"); con
            // -ea (Gradle) las corrutinas agregan " @coroutine#N" al nombre del hilo.
            assertTrue(threads!!.getValue("handler").contains("-http-nio-"), threads.toString())
            assertTrue(threads.getValue("io").startsWith("DefaultDispatcher-worker"), threads.toString())
        }
    }

    @Test
    fun `the Reactor context written by a WebFilter reaches the coroutine`() {
        client.get().uri("/trace").header("X-Trace-Id", "t-42").exchange()
            .expectBody().jsonPath("$.traceId").isEqualTo("t-42")
        client.get().uri("/trace").exchange()
            .expectBody().jsonPath("$.traceId").isEqualTo("sin-traza")
    }

    @Test
    fun `WebClient with awaitBody against coRouter routes`() = runBlocking {
        val fx = FxClient(WebClient.create("http://localhost:$port"))
        assertEquals(BigDecimal("0.9200"), fx.rate("USD", "EUR").rate)
        assertFailsWith<WebClientResponseException.NotFound> { fx.rate("USD", "JPY") }
        Unit
    }
}

/** El feed solo, sin Spring: en tiempo virtual (`runTest`), los `delay` no esperan de verdad. */
@OptIn(ExperimentalCoroutinesApi::class)
class PriceFeedTest {
    @Test
    fun `three ticks one second apart take three virtual seconds`() = runTest {
        val ticks = PriceFeed().ticks("KAPA", 3, every = 1.seconds).toList()
        assertEquals(listOf(0, 1, 2), ticks.map { it.seq })
        assertEquals(3_000, currentTime)
    }
}
