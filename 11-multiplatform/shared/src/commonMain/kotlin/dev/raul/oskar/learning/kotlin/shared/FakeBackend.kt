package dev.raul.oskar.learning.kotlin.shared

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf

/**
 * Una fuente falsa con datos inventados: la usan la demo, las pruebas y las apps de `composemp` (escritorio y web) para
 * mostrar los mismos datos sin backend. `MockEngine` está en commonMain a propósito: también la usan las apps.
 */
fun fakeBackend(): HttpClientEngine = MockEngine { request ->
    val json = headersOf(HttpHeaders.ContentType, "application/json")
    when (request.url.encodedPath) {
        "/accounts/ACC-00001234-82" -> respond("""{"id":"ACC-00001234-82","currency":"USD","balance":"994.00"}""", headers = json)
        "/accounts/ACC-00001234-82/movements" -> respond(
            """[{"entryId":1,"description":"Pago 1","direction":"C","amount":"1.00"},{"entryId":2,"description":"Pago 2","direction":"C","amount":"2.00"}]""",
            headers = json,
        )
        "/portfolio" -> respond(
            """[{"symbol":"ACME","quantity":10,"averageCost":"95.00"},{"symbol":"NUBE","quantity":100,"averageCost":"8.00"},{"symbol":"KAPA","quantity":2,"averageCost":"240.00"}]""",
            headers = json,
        )
        "/prices" -> respond(
            """[{"symbol":"ACME","price":"100.12","at":"2026-10-26T14:30:00Z"},{"symbol":"NUBE","price":"7.35","at":"2026-10-26T14:30:00Z"},{"symbol":"KAPA","price":"251.40","at":"2026-10-26T14:30:00Z"}]""",
            headers = json,
        )
        else -> respondError(HttpStatusCode.NotFound)
    }
}
