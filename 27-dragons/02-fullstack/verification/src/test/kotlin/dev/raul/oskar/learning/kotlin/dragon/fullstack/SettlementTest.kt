package dev.raul.oskar.learning.kotlin.dragon.fullstack

import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.OrderResult
import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.inMemoryLedgerStore
import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.settlingExchange
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** El puente de liquidación en memoria: el chequeo de saldo, el asiento balanceado y la conservación bajo carga. */
class SettlementTest {

    @Test
    fun `a purchase without balance is rejected before entering the book`() = runBlocking {
        val store = inMemoryLedgerStore().apply { deposit("ANA", 10_000) }
        val exchange = settlingExchange(store)
        val result = exchange.place(buy("o-1", "ANA", qty = 10, limit = 18_240))   // 1824.00 > 100.00
        assertIs<OrderResult.Rejected>(result)
        assertEquals(emptyList(), exchange.restingOrders("ACME"))
        assertEquals(10_000, store.balance("ANA"))
    }

    @Test
    fun `a purchase with balance ends in a balanced entry and a position`() = runBlocking {
        val store = inMemoryLedgerStore().apply {
            deposit("ANA", 1_000_000)
            grant("BEA", "ACME", 50)
        }
        val exchange = settlingExchange(store)
        assertIs<OrderResult.Accepted>(exchange.place(sell("s-1", "BEA", qty = 10, limit = 18_000)))
        val result = exchange.place(buy("b-1", "ANA", qty = 10, limit = 18_240))
        assertIs<OrderResult.Accepted>(result)
        val execution = result.executions.single()
        assertEquals(18_000, execution.priceCents)                                  // al precio de la orden en reposo
        assertEquals(1_000_000 - 180_000, store.balance("ANA"))
        assertEquals(180_000, store.balance("BEA"))
        assertEquals(10, store.position("ANA", "ACME"))
        assertEquals(40, store.position("BEA", "ACME"))
        val entry = store.entries().single { it.id == execution.journalEntryId }
        assertTrue(entry.isBalanced(), "$entry")
    }

    @Test
    fun `a repeated clientOrderId does not execute twice`() = runBlocking {
        val store = inMemoryLedgerStore().apply { deposit("ANA", 1_000_000); grant("BEA", "ACME", 50) }
        val exchange = settlingExchange(store)
        exchange.place(sell("s-1", "BEA", 10, 18_000))
        val first = exchange.place(buy("b-1", "ANA", 10, 18_240))
        val again = exchange.place(buy("b-1", "ANA", 10, 18_240))
        assertEquals(first, again)
        assertEquals(10, store.position("ANA", "ACME"))
    }

    @Test
    fun `under concurrent load the cash and the shares are conserved`() = runBlocking {
        val store = inMemoryLedgerStore()
        val accounts = (1..10).map { "ACC-$it" }
        accounts.forEach { store.deposit(it, 5_000_000); store.grant(it, "ACME", 1_000) }
        val exchange = settlingExchange(store)
        val random = Random(7)
        val orders = (1..500).map { i ->
            val account = accounts[random.nextInt(accounts.size)]
            val qty = random.nextLong(1, 20)
            val price = random.nextLong(17_500, 18_500)
            if (random.nextBoolean()) buy("o-$i", account, qty, price) else sell("o-$i", account, qty, price)
        }
        orders.chunked(50).map { chunk -> async { chunk.forEach { exchange.place(it) } } }.awaitAll()
        assertEquals(10 * 5_000_000L, accounts.sumOf { store.balance(it) })
        assertEquals(10 * 1_000L, accounts.sumOf { store.position(it, "ACME") })
        assertTrue(store.entries().all { it.isBalanced() })
        assertTrue(accounts.all { store.balance(it) >= 0 && store.position(it, "ACME") >= 0 })
    }
}
