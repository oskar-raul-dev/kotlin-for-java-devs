package dev.raul.oskar.learning.kotlin.sqldelight

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.MovementRow
import dev.raul.oskar.learning.kotlin.jdbc.money
import dev.raul.oskar.learning.kotlin.sqldelight.db.LocalDb
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.nio.file.Files
import java.sql.DriverManager
import java.sql.SQLException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SqlDelightTest {
    private val driver = inMemoryDriver()
    private val db = localDb(driver)
    private val ledger = LocalLedger(db)
    private val ana = "ACC-00001234-82"
    private val bea = "ACC-00005678-39"

    @AfterTest
    fun close() = driver.close()

    private fun pays(vararg ids: Int) = ids.map { MovementRow(it.toLong(), "Pago $it", 'D', money("$it.00")) }

    @Test
    fun `generated queries are typed and nullable where SQL says so`() {
        ledger.cache(AccountRow(ana, "USD", money("1000.00")))
        ledger.cache(AccountRow(bea, "EUR", money("250.50")))
        assertEquals(AccountRow(ana, "USD", money("1000.00")), ledger.account(ana))
        assertNull(ledger.account("ACC-00000000-00"))
        assertEquals(mapOf("EUR" to money("250.50"), "USD" to money("1000.00")), ledger.totals())
    }

    @Test
    fun `upsert replaces the cached balance`() {
        ledger.cache(AccountRow(ana, "USD", money("1000.00")))
        ledger.cache(AccountRow(ana, "USD", money("990.00")))
        assertEquals(listOf(AccountRow(ana, "USD", money("990.00"))), ledger.accounts())
    }

    @Test
    fun `saving the same sync twice does not duplicate and pages go by key`() {
        ledger.cache(AccountRow(bea, "USD", money("256.00")))
        ledger.saveMovements(bea, pays(1, 2, 3))
        ledger.saveMovements(bea, pays(2, 3))
        assertEquals(3, ledger.movementCount())
        assertEquals(listOf(2L), ledger.page(bea, afterEntryId = 1, limit = 1).map { it.entryId })
        assertEquals(money("6.00"), ledger.netFromMovements(bea))
    }

    @Test
    fun `INSERT OR IGNORE also swallows CHECK violations`() {
        ledger.cache(AccountRow(bea, "USD", money("256.00")))
        val bad = MovementRow(9, "Monto cero", 'D', money("0.00"))         // CHECK (amount_cents > 0)
        ledger.saveMovements(bea, pays(1, 2) + bad)                        // sin error: OR IGNORE cubre UNIQUE, NOT NULL y CHECK
        assertEquals(2, ledger.movementCount())
    }

    @Test
    fun `a failing statement rolls back the enclosing transaction`() {
        ledger.cache(AccountRow(bea, "USD", money("256.00")))
        assertFailsWith<SQLException> {
            db.transaction {                                               // las transacciones anidadas se unen a esta
                ledger.saveMovements(bea, pays(1, 2))
                ledger.saveMovements("ACC-00000000-00", pays(3))           // foreign key: OR IGNORE no la cubre
            }
        }
        assertEquals(0, ledger.movementCount())
    }

    @Test
    fun `foreign keys are on - a movement needs its account`() {
        assertFailsWith<SQLException> { ledger.saveMovements("ACC-00000000-00", pays(1)) }
    }

    @Test
    fun `a column adapter maps TEXT to BigDecimal`() {
        val watchlist = LocalWatchlist(db)
        listOf("NVDA", "AAPL").forEach { watchlist.add(it) }
        watchlist.setAlert("NVDA", money("150.25"))
        assertEquals(listOf("NVDA" to money("150.25"), "AAPL" to null), watchlist.all().map { it.symbol to it.alert_price })
        assertEquals(listOf(1L, 2L), watchlist.all().map { it.position })
    }

    @Test
    fun `a reactive query re-runs when any row of the table changes`() = runBlocking {
        ledger.cache(AccountRow(ana, "USD", money("1000.00")))
        withTimeout(5_000) {
            val emissions = ledger.accountsFlow().produceIn(this)
            assertEquals(1, emissions.receive().size)
            ledger.cache(AccountRow(bea, "USD", money("1.00")))                 // otra fila: igual se vuelve a consultar
            assertEquals(2, emissions.receive().size)
            emissions.cancel()
        }
    }

    @Test
    fun `a version 1 database is migrated to version 2 with its data intact`() {
        val file = Files.createTempFile("localdb-v1", ".db")
        try {
            // Una base "vieja": el esquema de la versión 1 (sin alert_price ni el índice) y user_version = 1.
            DriverManager.getConnection("jdbc:sqlite:$file").use { c ->
                c.createStatement().use { st ->
                    st.execute("CREATE TABLE account (id TEXT NOT NULL PRIMARY KEY, currency TEXT NOT NULL, balance_cents INTEGER NOT NULL)")
                    st.execute(
                        "CREATE TABLE movement (entry_id INTEGER NOT NULL, account_id TEXT NOT NULL REFERENCES account (id), " +
                            "description TEXT NOT NULL, direction TEXT NOT NULL CHECK (direction IN ('D', 'C')), " +
                            "amount_cents INTEGER NOT NULL CHECK (amount_cents > 0), PRIMARY KEY (entry_id, account_id))",
                    )
                    st.execute("CREATE TABLE watchlist (symbol TEXT NOT NULL PRIMARY KEY, position INTEGER NOT NULL)")
                    st.execute("INSERT INTO watchlist VALUES ('NVDA', 1)")
                    st.execute("INSERT INTO account VALUES ('$ana', 'USD', 100000)")
                    st.execute("PRAGMA user_version = 1")
                }
            }
            // El driver con el esquema ve user_version = 1 < 2 y corre 1.sqm.
            fileDriver(file.toString()).use { d ->
                val migrated = localDb(d)
                assertEquals(2L, LocalDb.Schema.version)
                assertEquals(AccountRow(ana, "USD", money("1000.00")), LocalLedger(migrated).account(ana))
                val watchlist = LocalWatchlist(migrated)
                watchlist.setAlert("NVDA", money("150.00"))
                assertEquals(money("150.00"), watchlist.all().single().alert_price)
            }
        } finally {
            Files.deleteIfExists(file)
        }
    }

    @Test
    fun `cents keep money exact`() {
        assertEquals(1050L, money("10.50").toCents())
        assertEquals(money("10.50"), 1050L.fromCents())
        assertFailsWith<ArithmeticException> { java.math.BigDecimal("10.505").toCents() }   // un tercer decimal no cabe
        assertTrue(JdbcSqliteDriver.IN_MEMORY.startsWith("jdbc:sqlite:"))
    }
}
