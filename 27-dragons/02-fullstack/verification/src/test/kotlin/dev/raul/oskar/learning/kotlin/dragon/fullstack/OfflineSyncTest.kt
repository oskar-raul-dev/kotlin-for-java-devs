package dev.raul.oskar.learning.kotlin.dragon.fullstack

import dev.raul.oskar.learning.kotlin.dragon.fullstack.client.ExchangeApi
import dev.raul.oskar.learning.kotlin.dragon.fullstack.client.OfflineFirstClient
import dev.raul.oskar.learning.kotlin.dragon.fullstack.client.inMemoryOutbox
import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.OrderRequest
import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.OrderResult
import kotlinx.coroutines.runBlocking
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** La app que funciona sin red: una operación hecha sin conexión llega al servidor exactamente una vez. */
class OfflineSyncTest {

    /** Un servidor de mentira que se cae las primeras `failures` veces y cuenta cuántas veces procesó cada orden. */
    private class FlakyApi(var failures: Int) : ExchangeApi {
        val processed = mutableMapOf<String, Int>()
        override suspend fun place(order: OrderRequest): OrderResult {
            if (failures-- > 0) throw IOException("sin red")
            processed.merge(order.clientOrderId, 1, Int::plus)
            return OrderResult.Accepted(orderId = processed.size.toLong(), executions = emptyList())
        }
        override suspend fun balance(accountId: String): Long = 0
    }

    @Test
    fun `an order placed offline is queued and synced exactly once`() = runBlocking {
        val api = FlakyApi(failures = 3)
        val client = OfflineFirstClient(api, inMemoryOutbox())
        assertNull(client.placeOrder(buy("b-1", "ANA", 1, 18_000)))     // sin red: queda en la cola
        assertEquals(1, client.pendingCount())
        client.sync(); client.sync()                                      // dos intentos más que fallan
        client.sync()                                                     // ahora hay red
        client.sync()                                                     // nada pendiente: no se repite
        assertEquals(mapOf("b-1" to 1), api.processed)
        assertEquals(0, client.pendingCount())
    }

    @Test
    fun `with network the order goes straight to the server`() = runBlocking {
        val api = FlakyApi(failures = 0)
        val client = OfflineFirstClient(api, inMemoryOutbox())
        val result = client.placeOrder(buy("b-1", "ANA", 1, 18_000))
        assertEquals(OrderResult.Accepted(1, emptyList()), result)
        assertEquals(0, client.pendingCount())
    }
}
