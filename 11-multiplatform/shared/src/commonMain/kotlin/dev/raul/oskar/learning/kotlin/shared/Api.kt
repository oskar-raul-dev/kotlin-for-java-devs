package dev.raul.oskar.learning.kotlin.shared

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// La red en código común: el cliente de Ktor de 10-ktor, con el motor de cada plataforma (expect fun platformEngine).

/** Lo que devuelve el backend (inventado). Los montos viajan como texto ("100.12") para no pasar por Double. */
@Serializable
data class AccountDto(val id: String, val currency: String, val balance: String)

@Serializable
data class MovementDto(val entryId: Long, val description: String, val direction: String, val amount: String)

@Serializable
data class PositionDto(val symbol: String, val quantity: Long, val averageCost: String)

@Serializable
data class PriceDto(val symbol: String, val price: String, val at: String)

/** El motor de Ktor de cada plataforma: CIO en la JVM, OkHttp en Android, Darwin en iOS, Js en el navegador. */
expect fun platformEngine(): HttpClientEngine

fun bankClient(engine: HttpClientEngine = platformEngine()): HttpClient = HttpClient(engine) {
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    expectSuccess = true
}

class BankApi(private val client: HttpClient, private val baseUrl: String = "https://api.example.test") {
    suspend fun account(id: String): AccountDto = client.get("$baseUrl/accounts/$id").body()
    suspend fun movements(id: String): List<MovementDto> = client.get("$baseUrl/accounts/$id/movements").body()
    suspend fun positions(): List<PositionDto> = client.get("$baseUrl/portfolio").body()
    suspend fun prices(): List<PriceDto> = client.get("$baseUrl/prices").body()
}
