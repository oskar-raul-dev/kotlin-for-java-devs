package dev.raul.oskar.learning.kotlin.dragon.fullstack.client

import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.OrderRequest
import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.OrderResult
import io.ktor.client.HttpClient

// 🐉 2 · El repositorio del cliente. Aquí va en la JVM para que las pruebas lo usen; en tu solución, este código vive en
// commonMain del cliente KMP (Android, escritorio y web) sin cambios, con SQLDelight como cola local (04 · sqldelight).

/** La API remota vista desde el cliente. */
interface ExchangeApi {
    suspend fun place(order: OrderRequest): OrderResult
    suspend fun balance(accountId: String): Long
}

/** La implementación HTTP con el cliente de Ktor (`11 · shared`). */
fun ktorExchangeApi(http: HttpClient, baseUrl: String): ExchangeApi = TODO("🐉 2: el cliente HTTP")

/** La cola de operaciones hechas sin red (el *outbox* local). */
interface Outbox {
    suspend fun enqueue(order: OrderRequest)
    suspend fun pending(): List<OrderRequest>
    suspend fun markSent(clientOrderId: String)
}

fun inMemoryOutbox(): Outbox = TODO("🐉 2: la cola local")

/**
 * El cliente *offline-first*: `placeOrder` guarda la orden en la cola y la intenta mandar; si no hay red, queda
 * pendiente. `sync` manda lo pendiente: cada orden llega al servidor **exactamente una vez** aunque haya reintentos
 * (por `clientOrderId`).
 */
class OfflineFirstClient(private val api: ExchangeApi, private val outbox: Outbox) {
    suspend fun placeOrder(order: OrderRequest): OrderResult? = TODO("🐉 2: orden con o sin red")

    suspend fun sync(): Int = TODO("🐉 2: sincronizar lo pendiente")

    suspend fun pendingCount(): Int = TODO("🐉 2: lo que falta mandar")
}
