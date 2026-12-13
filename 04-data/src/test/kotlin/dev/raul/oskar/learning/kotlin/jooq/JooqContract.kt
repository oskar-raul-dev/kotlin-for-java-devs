package dev.raul.oskar.learning.kotlin.jooq

import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.money
import dev.raul.oskar.learning.kotlin.jooq.generated.tables.references.ACCOUNT
import org.jooq.DSLContext
import org.jooq.exception.DataAccessException
import org.jooq.exception.TooManyRowsException
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Las mismas pruebas para H2, PostgreSQL y MySQL. El esquema sale del modelo generado (`recreateSchema`), y la
 * analítica del Mercado se compara uno a uno con el cálculo en memoria (`InMemoryMarket`).
 */
abstract class JooqContract {

    protected abstract fun db(): JooqDb?

    private lateinit var connection: java.sql.Connection
    protected lateinit var ctx: DSLContext
    private lateinit var repo: JooqLedgerRepository

    private val day = LocalDate.of(2026, 10, 7)
    private val ana = "ACC-00001234-82"
    private val bea = "ACC-00005678-39"

    @BeforeTest
    fun setUp() {
        val d = db()
        org.junit.jupiter.api.Assumptions.assumeTrue(d != null, "base no disponible: levanta su docker compose")
        connection = d!!.open()
        ctx = org.jooq.impl.DSL.using(connection, d.dialect)
        ctx.recreateSchema()
        repo = JooqLedgerRepository(ctx)
    }

    @AfterTest
    fun tearDown() {
        if (::connection.isInitialized) connection.close()
    }

    private fun twoAccounts() =
        repo.openAccounts(listOf(AccountRow(ana, "USD", money("1000.00")), AccountRow(bea, "USD", money("250.00"))))

    @Test
    fun `multi-row insert and typed queries`() {
        assertEquals(2, twoAccounts())
        assertEquals(listOf(ana, bea), repo.accounts().map { it.id })
        assertEquals(AccountRow(ana, "USD", money("1000.00")), repo.findAccount(ana))
        assertNull(repo.findAccount("x' OR '1'='1"))
        assertEquals(money("1250.00"), repo.totalBalance("USD"))
        assertEquals(money("0"), repo.totalBalance("EUR"))
    }

    @Test
    fun `transfer in transactionResult is one balanced entry`() {
        twoAccounts()
        val first = repo.transfer("k-1", ana, bea, money("10.00"), "Pago 1", day)
        val second = repo.transfer("k-2", ana, bea, money("20.00"), "Pago 2", day)
        assertTrue(second > first)
        assertEquals(listOf(first to 'D', second to 'D'), repo.movements(bea).map { it.entryId to it.direction })
        assertEquals(money("970.00"), repo.findAccount(ana)!!.balance)
        assertEquals(emptyList(), repo.unbalancedEntries())
        assertEquals(listOf("Pago 1", "Pago 2"), repo.entriesMatching("pago"))
    }

    @Test
    fun `a failing transfer rolls back and the error is a DataAccessException`() {
        twoAccounts()
        assertFails { repo.transfer("k-1", bea, ana, money("300.00"), "Sin fondos", day) }
        repo.transfer("k-2", ana, bea, money("10.00"), "Pago", day)
        assertFailsWith<DataAccessException> { repo.transfer("k-2", ana, bea, money("10.00"), "Otra vez", day) }
        assertEquals(money("990.00"), repo.findAccount(ana)!!.balance)
        assertEquals(1, repo.movements(bea).size)
    }

    @Test
    fun `fetchOne throws with two rows and fetchAny does not`() {
        twoAccounts()
        val query = ctx.selectFrom(ACCOUNT).where(ACCOUNT.CURRENCY.eq("USD"))
        assertFailsWith<TooManyRowsException> { query.fetchOne() }
        assertEquals(ana, ctx.selectFrom(ACCOUNT).where(ACCOUNT.CURRENCY.eq("USD")).orderBy(ACCOUNT.ID).fetchAny()!!.id)
    }

    @Test
    fun `upsert written once works in every dialect`() {
        repo.upsertRate("EUR", money("1.08"))
        repo.upsertRate("EUR", money("1.09"))
        assertEquals(BigDecimal("1.0900"), repo.rate("EUR"))
    }

    @Test
    fun `daily VWAP in SQL equals the in-memory calculation`() {
        val ticks = tickSeries("NVDA", BigDecimal("140.0000"), days = 5, perDay = 12, seed = 42) +
            tickSeries("AAPL", BigDecimal("230.0000"), days = 5, perDay = 12, seed = 43)
        MarketAnalytics(ctx).insert(ticks)
        val expected = InMemoryMarket.dailyVwap(ticks.filter { it.symbol == "NVDA" })
        assertEquals(5, expected.size)
        assertEquals(expected, MarketAnalytics(ctx).dailyVwap("NVDA"))
    }

    @Test
    fun `moving average with a ROWS window equals the in-memory calculation`() {
        val ticks = tickSeries("MSFT", BigDecimal("420.0000"), days = 2, perDay = 15, seed = 7)
        MarketAnalytics(ctx).insert(ticks)
        assertEquals(InMemoryMarket.movingAverage(ticks, 5), MarketAnalytics(ctx).movingAverage("MSFT", 5))
    }
}
