package dev.raul.oskar.learning.kotlin.client

import dev.raul.oskar.learning.kotlin.cases.Quote
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * La configuración común de los clientes del curso: JSON, `expectSuccess` (un 4xx/5xx **lanza**: por defecto no, y se
 * deserializaría el cuerpo de error), reintentos con espera exponencial solo ante errores del servidor y tiempos
 * límite. El motor se pasa por parámetro: CIO en producción, `MockEngine` en las pruebas.
 *
 * Un `HttpClient` se crea **una vez** y se cierra al final (tiene un pool de conexiones y sus corrutinas): uno por
 * pedido abre conexiones que no se reutilizan.
 */
fun marketClient(
    engine: HttpClientEngine = CIO.create(),
    baseUrl: String = "http://localhost:8081",
    maxRetries: Int = 3,
    requestTimeoutMillis: Long = 2_000,
    extra: HttpClientConfig<*>.() -> Unit = {},
): HttpClient = HttpClient(engine) {
    expectSuccess = true
    install(ContentNegotiation) { json() }
    install(HttpRequestRetry) {
        // Reintenta ante 5xx y fallas de red; un POST solo si lleva clave de idempotencia (si no, podría duplicar).
        retryIf(maxRetries) { request, response -> response.status.value >= 500 && safeToRetry(request.method, request.headers.contains(IDEMPOTENCY_HEADER)) }
        retryOnExceptionIf(maxRetries) { request, _ -> safeToRetry(request.method, request.headers.contains(IDEMPOTENCY_HEADER)) }
        exponentialDelay(base = 2.0, maxDelayMs = 1_000)
    }
    install(HttpTimeout) { this.requestTimeoutMillis = requestTimeoutMillis }
    defaultRequest { url(baseUrl) }
    extra()
}

const val IDEMPOTENCY_HEADER = "Idempotency-Key"

/** GET, PUT, DELETE son idempotentes por definición (RFC 9110); un POST solo si trae su clave. */
fun safeToRetry(method: HttpMethod, hasIdempotencyKey: Boolean): Boolean = method != HttpMethod.Post || hasIdempotencyKey

/** El cliente de cotizaciones del Mercado contra el servidor de `server`. */
class QuoteClient(private val http: HttpClient) {
    suspend fun quote(ticker: String): Quote = http.get("/quotes/$ticker").body()
    suspend fun quotes(): List<Quote> = http.get("/quotes").body()
}

@Serializable
data class TransferRequest(val from: String, val to: String, val amount: String, val currency: String)

@Serializable
data class TransferReceipt(val entryId: Long, val idempotencyKey: String)

/**
 * Un cliente de la API de transferencias del Banco. La clave de idempotencia se genera **una vez** por transferencia y
 * va en la petición: los reintentos de `HttpRequestRetry` repiten la misma petición, así que llevan la misma clave, y
 * el servidor no duplica el asiento (prueba `a retried POST always carries the same idempotency key`).
 */
class TransferClient(private val http: HttpClient) {
    suspend fun transfer(request: TransferRequest, key: String = UUID.randomUUID().toString()): TransferReceipt =
        http.post("/transfers") {
            header(IDEMPOTENCY_HEADER, key)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
}
