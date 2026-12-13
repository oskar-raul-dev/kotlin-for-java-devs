@file:OptIn(ExperimentalCoroutinesApi::class)

package dev.raul.oskar.learning.kotlin.shared

import app.cash.turbine.test
import dev.raul.oskar.learning.kotlin.kmp.Cents
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

/** Corren en la JVM y en el simulador de iOS (y en un navegador para wasmJs, fuera del agregado). */
class SharedTest {
    private val ana = "ACC-00001234-82"

    @Test
    fun `the api parses json from a MockEngine`() = runTest {
        val api = BankApi(bankClient(fakeBackend()))
        assertEquals(AccountDto(ana, "USD", "994.00"), api.account(ana))
        assertEquals(listOf("ACME", "NUBE", "KAPA"), api.positions().map { it.symbol })
    }

    @Test
    fun `the repository caches what the network returned`() = runTest {
        val store = LocalStore(testDatabase())
        val (account, fromCache) = PortfolioRepository(BankApi(bankClient(fakeBackend())), store).balance(ana)
        assertFalse(fromCache)
        assertEquals(CachedAccount(ana, "USD", Cents(99_400)), account)
        assertEquals(account, store.account(ana))
        assertEquals(2, store.movements(ana).size)
    }

    @Test
    fun `without network the repository answers from the cache`() = runTest {
        val store = LocalStore(testDatabase())
        store.cache(CachedAccount(ana, "USD", Cents(50_000)))
        val down = BankApi(bankClient(MockEngine { respondError(HttpStatusCode.ServiceUnavailable) }))
        val (account, fromCache) = PortfolioRepository(down, store).balance(ana)
        assertTrue(fromCache)
        assertEquals(Cents(50_000), account!!.balance)
    }

    @Test
    fun `the portfolio uses the last prices`() = runTest {
        val rows = PortfolioRepository(BankApi(bankClient(fakeBackend())), LocalStore(testDatabase())).portfolio()
        assertEquals(listOf("ACME", "NUBE", "KAPA"), rows.map { it.symbol })         // por valor: 1001.20, 735.00, 502.80
        assertEquals(Cents(5_120), rows.first { it.symbol == "ACME" }.pnl)
    }

    @Test
    fun `the copied sq files work - movements do not duplicate and the adapter maps Cents`() = runTest {
        val store = LocalStore(testDatabase())
        store.cache(CachedAccount(ana, "USD", Cents(99_400)))
        val pays = listOf(CachedMovement(1, "Pago 1", 'C', Cents(100)), CachedMovement(2, "Pago 2", 'C', Cents(200)))
        store.saveMovements(ana, pays)
        store.saveMovements(ana, pays)
        assertEquals(2, store.movementCount())
        store.watch("ACME", Cents(15_025))
        store.watch("NUBE")
        assertEquals(listOf("ACME" to Cents(15_025), "NUBE" to null), store.watchlist())
    }

    @Test
    fun `a sqldelight flow re-emits on any change unless distinctUntilChanged`() = runTest {
        val store = LocalStore(testDatabase())
        store.cache(CachedAccount(ana, "USD", Cents(100)))
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        store.accountsFlowRaw(dispatcher).test {
            assertEquals(1, awaitItem().size)
            store.cache(CachedAccount(ana, "USD", Cents(100)))          // la misma fila, sin cambios
            assertEquals(1, awaitItem().size)                           // igual vuelve a emitir
            cancelAndIgnoreRemainingEvents()
        }
        store.accountsFlow(dispatcher).test {
            assertEquals(1, awaitItem().size)
            store.cache(CachedAccount(ana, "USD", Cents(100)))
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `the market day is New York time with daylight saving on every platform`() {
        // El horario de verano de EE. UU. termina el 1 de noviembre de 2026.
        assertEquals(-4, MarketCalendar.utcOffsetHours(Instant.parse("2026-10-30T14:00:00Z")))
        assertEquals(-5, MarketCalendar.utcOffsetHours(Instant.parse("2026-11-02T14:00:00Z")))
        assertTrue(MarketCalendar.isOpen(Instant.parse("2026-10-30T13:30:00Z")))   // 9:30 EDT
        assertFalse(MarketCalendar.isOpen(Instant.parse("2026-11-02T14:00:00Z")))  // 9:00 EST: todavía cerrado
        assertTrue(MarketCalendar.isOpen(Instant.parse("2026-11-02T14:30:00Z")))   // 9:30 EST
        assertEquals(LocalDate(2026, 10, 26), MarketCalendar.marketDay(Instant.parse("2026-10-27T02:00:00Z")))
    }
}
