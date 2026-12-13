package dev.raul.oskar.learning.kotlin.exposed

import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.money
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Las trampas del temario, en H2 (sin Docker): transacción, caché de la capa DAO, N+1 y decimales. */
class ExposedTest {
    private val db = h2Database("exposed-traps-" + UUID.randomUUID())
    private val repo = ExposedLedgerRepository(db)
    private val dao = DaoLedger(db)
    private val ana = "ACC-00001234-82"
    private val bea = "ACC-00005678-39"
    private val day = LocalDate.of(2026, 10, 7)

    @BeforeTest
    fun setUp() {
        repo.recreateSchema()
        repo.openAccounts(listOf(AccountRow(ana, "USD", money("1000.00")), AccountRow(bea, "USD", money("250.00"))))
    }

    @Test
    fun `a query used outside its transaction fails`() {
        val query = transaction(db) { Accounts.selectAll() }       // la consulta es perezosa: todavía no corrió
        val error = assertFailsWith<IllegalStateException> { query.toList() }
        assertTrue("transaction" in error.message.orEmpty().lowercase(), error.message)
    }

    @Test
    fun `the DAO layer gives the same balances as the DSL`() {
        val id = dao.transfer("k-1", ana, bea, money("10.00"), "Pago", day)
        assertTrue(id > 0)
        assertEquals(money("990.00"), repo.findAccount(ana)!!.balance)
        assertEquals(money("260.00"), repo.findAccount(bea)!!.balance)
        assertEquals(emptyList(), repo.unbalancedEntries())
        assertEquals(2, dao.postingCount(ana) + dao.postingCount(bea))
    }

    @Test
    fun `an entity already loaded does not see an update made with the DSL until refresh`() {
        val (stale, refreshed) = dao.staleAfterDslUpdate(ana, money("1.00"))
        assertEquals(money("1000.00"), stale)
        assertEquals(money("1.00"), refreshed)
    }

    @Test
    fun `walking references from the DAO is N+1 and with() fixes it`() {
        (1..5).forEach { repo.transfer("k-$it", ana, bea, money("$it.00"), "Pago $it", day) }
        val (lazy, lazySelects) = dao.descriptionsNPlusOne(bea)
        val (eager, eagerSelects) = dao.descriptionsEager(bea)
        assertEquals(lazy, eager)
        assertEquals(1 + 5, lazySelects)                             // las líneas + un SELECT por asiento
        assertEquals(2, eagerSelects)                                // las líneas + todos los asientos de una vez
    }

    @Test
    fun `the recorder keeps the SQL with its parameters`() {
        val recorder = SqlRecorder()
        transaction(db) {
            addLogger(recorder)
            Accounts.selectAll().where { Accounts.id eq ana }.toList()
        }
        assertEquals(1, recorder.selects())
        assertTrue(ana in recorder.statements.single(), recorder.statements.single())
    }

    @Test
    fun `a decimal with more scale than the column is rounded silently`() {
        // decimal(14, 2) y un monto con 3 decimales: ni Exposed ni H2 lo rechazan; la base lo redondea y no avisa.
        // (Medido en H2: 10.005 → 10.01. Cada motor decide; el ejercicio 12 lo mide en PostgreSQL y MySQL.)
        transaction(db) {
            Accounts.insert {
                it[id] = "ACC-00009999-01"
                it[currency] = "USD"
                it[balance] = BigDecimal("10.005")
            }
        }
        assertEquals(money("10.01"), repo.findAccount("ACC-00009999-01")!!.balance)
    }
}
