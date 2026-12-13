package dev.raul.oskar.learning.kotlin.exposed

import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.money
import kotlinx.coroutines.runBlocking
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.Database
import java.time.LocalDate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Las mismas pruebas del DSL para H2, PostgreSQL y MySQL, como el contrato de `jdbc`. Cada subclase dice dónde está la
 * base; si devuelve `null`, la prueba queda SKIPPED. El esquema lo crea SchemaUtils en cada motor desde `Tables.kt`.
 */
abstract class ExposedLedgerContract {

    protected abstract fun database(): Database?

    protected lateinit var db: Database
    private lateinit var repo: ExposedLedgerRepository

    private val day = LocalDate.of(2026, 10, 7)
    private val ana = "ACC-00001234-82"
    private val bea = "ACC-00005678-39"

    @BeforeTest
    fun setUp() {
        val d = database()
        org.junit.jupiter.api.Assumptions.assumeTrue(d != null, "base no disponible: levanta su docker compose")
        db = d!!
        repo = ExposedLedgerRepository(db).also { it.recreateSchema() }
    }

    private fun twoAccounts() =
        repo.openAccounts(listOf(AccountRow(ana, "USD", money("1000.00")), AccountRow(bea, "USD", money("250.00"))))

    @Test
    fun `batch insert and typed queries`() {
        assertEquals(2, twoAccounts())
        assertEquals(listOf(ana, bea), repo.accounts().map { it.id })
        assertEquals(AccountRow(ana, "USD", money("1000.00")), repo.findAccount(ana))
        assertNull(repo.findAccount("ACC-00000000-00"))
        assertEquals(money("1250.00"), repo.totalBalance("USD"))
        assertEquals(money("0"), repo.totalBalance("EUR"))          // SUM de cero filas: null → cero
    }

    @Test
    fun `values are bound as parameters - no sql injection`() {
        twoAccounts()
        assertNull(repo.findAccount("x' OR '1'='1"))
    }

    @Test
    fun `transfer is one balanced entry with relative updates`() {
        twoAccounts()
        val first = repo.transfer("k-1", ana, bea, money("10.00"), "Pago 1", day)
        val second = repo.transfer("k-2", ana, bea, money("20.00"), "Pago 2", day)
        assertTrue(second > first)
        assertEquals(listOf(first to 'D', second to 'D'), repo.movements(bea).map { it.entryId to it.direction })
        assertEquals(money("970.00"), repo.findAccount(ana)!!.balance)
        assertEquals(emptyList(), repo.unbalancedEntries())
        assertEquals(listOf("Pago 1", "Pago 2"), repo.entriesMatching("PAGO"))
    }

    @Test
    fun `a transfer without funds rolls back the whole transaction`() {
        twoAccounts()
        assertFails { repo.transfer("k-1", bea, ana, money("300.00"), "Sin fondos", day) }   // CHECK de SchemaUtils
        assertEquals(money("250.00"), repo.findAccount(bea)!!.balance)
        assertEquals(emptyList(), repo.movements(bea))
    }

    @Test
    fun `a repeated idempotency key is an ExposedSQLException`() {
        twoAccounts()
        repo.transfer("k-1", ana, bea, money("10.00"), "Pago", day)
        assertFailsWith<ExposedSQLException> { repo.transfer("k-1", ana, bea, money("10.00"), "Otra vez", day) }
        assertEquals(money("990.00"), repo.findAccount(ana)!!.balance)
    }

    @Test
    fun `upsert is translated to each engine`() {
        repo.upsertRate("EUR", money("1.08"))
        repo.upsertRate("EUR", money("1.09"))
        assertEquals(java.math.BigDecimal("1.0900"), repo.rate("EUR"))
    }

    @Test
    fun `suspendTransaction gives the same answer from a coroutine`() = runBlocking {
        twoAccounts()
        assertEquals(money("1250.00"), repo.totalBalanceSuspending("USD"))
    }
}
