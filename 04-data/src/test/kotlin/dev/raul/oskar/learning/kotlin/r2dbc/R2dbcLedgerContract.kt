package dev.raul.oskar.learning.kotlin.r2dbc

import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.money
import io.r2dbc.pool.ConnectionPool
import io.r2dbc.spi.R2dbcException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.time.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Las mismas pruebas para H2, PostgreSQL y MySQL, como `LedgerRepositoryContract` de `jdbc`. Cada subclase dice dónde
 * está la base; si devuelve `null` o la base no responde, la prueba queda SKIPPED. `runBlocking` y no `runTest`: los
 * drivers corren en sus propios hilos (Netty, Reactor), que no conocen el reloj virtual.
 */
abstract class R2dbcLedgerContract {

    protected abstract val dialect: R2dbcDialect
    protected abstract fun config(): R2dbcConfig?

    private lateinit var pool: ConnectionPool
    private lateinit var repo: R2dbcLedgerRepository

    private val day = LocalDate.of(2026, 10, 7)
    private val ana = "ACC-00001234-82"
    private val bea = "ACC-00005678-39"

    @BeforeTest
    fun setUp() = runBlocking {
        val cfg = config()
        val reachable = cfg != null && cfg.pool(maxSize = 1).let { p -> try { p.isReachable() } finally { p.disposeLater().awaitFirstOrNull() } }
        org.junit.jupiter.api.Assumptions.assumeTrue(reachable, "${dialect.name} no disponible: levanta su docker compose")
        pool = cfg!!.pool(maxSize = 2, acquireTimeout = java.time.Duration.ofSeconds(3))
        repo = R2dbcLedgerRepository(pool, dialect).also { it.recreateSchema() }
    }

    @AfterTest
    fun tearDown() = runBlocking {
        if (::pool.isInitialized) pool.disposeLater().awaitFirstOrNull()
        Unit
    }

    private suspend fun twoAccounts() =
        repo.openAccounts(listOf(AccountRow(ana, "USD", money("1000.00")), AccountRow(bea, "USD", money("250.00"))))

    @Test
    fun `batch insert and queries`() = runBlocking {
        assertEquals(2L, twoAccounts())
        assertEquals(listOf(ana, bea), repo.accounts().map { it.id }.toList())
        assertEquals(AccountRow(ana, "USD", money("1000.00")), repo.findAccount(ana))
        assertNull(repo.findAccount("ACC-00000000-00"))
        assertEquals(money("1250.00"), repo.totalBalance("USD"))
    }

    @Test
    fun `sum over no rows is zero not null`() = runBlocking {
        assertEquals(money("0"), repo.totalBalance("USD"))
    }

    @Test
    fun `parameters are not sql injection`() = runBlocking {
        twoAccounts()
        assertNull(repo.findAccount("x' OR '1'='1"))
    }

    @Test
    fun `transfer returns the generated entry id and the movements come as a flow`() = runBlocking {
        twoAccounts()
        val first = repo.transfer("k-1", ana, bea, money("10.00"), "Pago 1", day)
        val second = repo.transfer("k-2", ana, bea, money("20.00"), "Pago 2", day)
        assertTrue(second > first)
        assertEquals(listOf(first to 'D', second to 'D'), repo.movements(bea).map { it.entryId to it.direction }.toList())
        assertEquals(money("970.00"), repo.findAccount(ana)!!.balance)
        assertEquals(emptyList(), repo.unbalancedEntries())
    }

    @Test
    fun `a transfer without funds rolls back the whole entry`() = runBlocking {
        twoAccounts()
        assertFails { repo.transfer("k-1", bea, ana, money("300.00"), "Sin fondos", day) }   // CHECK (balance >= 0)
        assertEquals(money("250.00"), repo.findAccount(bea)!!.balance)
        assertEquals(emptyList(), repo.movements(bea).toList())
    }

    @Test
    fun `a repeated idempotency key fails and changes nothing`() = runBlocking {
        twoAccounts()
        repo.transfer("k-1", ana, bea, money("10.00"), "Pago", day)
        val error = runCatching { repo.transfer("k-1", ana, bea, money("10.00"), "Pago otra vez", day) }.exceptionOrNull()
        assertTrue(error is R2dbcException, "se esperaba una R2dbcException y llegó $error")
        assertEquals(money("990.00"), repo.findAccount(ana)!!.balance)
    }

    @Test
    fun `a transfer to a missing account is rolled back`() = runBlocking {
        twoAccounts()
        assertFails { repo.transfer("k-1", ana, "ACC-00000000-00", money("10.00"), "Nadie", day) }
        assertEquals(money("1000.00"), repo.findAccount(ana)!!.balance)
    }

    @Test
    fun `cancelling a flow gives the connection back to the pool`() = runBlocking {
        twoAccounts()
        (1..5).forEach { repo.transfer("k-$it", ana, bea, money("$it.00"), "Pago $it", day) }
        // El pool tiene 2 conexiones: si first() dejara la suya tomada, tres veces seguidas agotarían el pool.
        withTimeout(5_000) {
            repeat(3) { repo.movements(bea).first() }
            assertEquals(5, repo.movements(bea).toList().size)
        }
    }

    @Test
    fun `the transaction lives in the connection - another connection does not see uncommitted rows`() = runBlocking {
        twoAccounts()
        val seenFromOutside = pool.inTransaction {
            update("UPDATE account SET status = ${dialect.p(1)} WHERE id = ${dialect.p(2)}", "FROZEN", ana)
            repo.findAccount(ana)!!.status                       // repo usa OTRA conexión del pool
        }
        assertEquals("OPEN", seenFromOutside)
        assertEquals("FROZEN", repo.findAccount(ana)!!.status)  // después del commit, sí
    }

    @Test
    fun `a flow is cold - nothing runs until it is collected`() = runBlocking {
        val flow = repo.accounts()                               // no abre conexión todavía
        twoAccounts()                                            // las filas se insertan después de crear el flow
        assertEquals(2, flow.toList().size)
        assertEquals(2, flow.toList().size)                      // cada colección vuelve a consultar
    }
}
