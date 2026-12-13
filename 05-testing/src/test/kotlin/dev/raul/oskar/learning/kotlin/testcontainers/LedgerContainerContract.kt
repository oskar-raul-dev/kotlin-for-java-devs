package dev.raul.oskar.learning.kotlin.testcontainers

import dev.raul.oskar.learning.kotlin.cases.Money
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.testcontainers.containers.JdbcDatabaseContainer
import java.sql.Connection
import java.sql.SQLException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

/**
 * El contrato del ledger contra una base de Testcontainers: cada subclase da su contenedor único y su dialecto. La
 * base es compartida por toda la suite, así que cada prueba recrea el esquema (prepara y borra sus datos). Sin
 * Docker, SKIPPED.
 */
abstract class LedgerContainerContract {
    protected abstract val dialect: LedgerDialect
    protected abstract fun container(): JdbcDatabaseContainer<*>

    private val opened = mutableListOf<Connection>()
    private lateinit var repo: LedgerRepository
    private val ana = "ACC-00001234-82"
    private val bea = "ACC-00005678-39"

    private fun connection(): Connection = container().connect().also { opened += it }

    @BeforeTest
    fun setUp() {
        assumeTrue(dockerAvailable(), "sin Docker: Testcontainers no puede arrancar ${dialect.name}")
        repo = LedgerRepository(connection(), dialect).apply {
            recreateSchema()
            openAccount(ana, Money.of("1000.00"))
            openAccount(bea, Money.of("250.00"))
        }
    }

    @AfterTest
    fun tearDown() = opened.forEach { it.close() }

    @Test
    fun `a transfer moves both balances`() {
        repo.transfer("k-1", ana, bea, Money.of("100.00"), "Pago")
        assertEquals(Money.of("900.00"), repo.balance(ana))
        assertEquals(Money.of("350.00"), repo.balance(bea))
    }

    @Test
    fun `a transfer without funds rolls back the whole entry`() {
        assertFailsWith<SQLException> { repo.transfer("k-1", bea, ana, Money.of("300.00"), "Sin fondos") }   // CHECK (balance >= 0)
        assertEquals(Money.of("250.00"), repo.balance(bea))
        assertEquals(Money.of("1000.00"), repo.balance(ana))
    }

    @Test
    fun `a repeated idempotency key fails and changes nothing`() {
        repo.transfer("k-1", ana, bea, Money.of("10.00"), "Pago")
        assertFailsWith<SQLException> { repo.transfer("k-1", ana, bea, Money.of("10.00"), "Otra vez") }
        assertEquals(Money.of("990.00"), repo.balance(ana))
    }

    @Test
    fun `read-modify-write in two transactions loses an update`() {
        val (c1, c2) = connection() to connection()
        c1.autoCommit = false; c2.autoCommit = false
        val seen1 = c1.balanceOf(ana)!!                               // los dos leen 1000.00
        val seen2 = c2.balanceOf(ana)!!
        c1.writeBalance(ana, (seen1 - Money.of("100.00")).amount); c1.commit()
        c2.writeBalance(ana, (seen2 - Money.of("200.00")).amount); c2.commit()
        // Se cobraron 300.00 y faltan 200.00: el retiro de 100.00 se perdió. Ninguno de los dos motores lo rechaza
        // con su aislamiento por defecto.
        assertEquals(Money.of("800.00"), repo.balance(ana))
    }

    @Test
    fun `select for update makes the second transaction wait and nothing is lost`() {
        val (c1, c2) = connection() to connection()
        c1.autoCommit = false; c2.autoCommit = false
        val seen1 = c1.balanceOf(ana, forUpdate = true)!!             // c1 bloquea la fila
        val second = CompletableFuture.supplyAsync {
            val seen2 = c2.balanceOf(ana, forUpdate = true)!!          // espera a que c1 confirme
            c2.writeBalance(ana, (seen2 - Money.of("200.00")).amount); c2.commit()
            seen2
        }
        Thread.sleep(300)
        assertFalse(second.isDone, "la segunda transacción tendría que estar esperando el bloqueo")
        c1.writeBalance(ana, (seen1 - Money.of("100.00")).amount); c1.commit()
        assertEquals(Money.of("900.00"), second.get(10, TimeUnit.SECONDS))   // leyó el valor ya confirmado
        assertEquals(Money.of("700.00"), repo.balance(ana))
    }

    @Test
    fun `the default isolation decides what an open transaction sees on a re-read`() {
        val (c1, c2) = connection() to connection()
        c1.autoCommit = false
        assertEquals(Money.of("1000.00"), c1.balanceOf(ana))
        c2.writeBalance(ana, Money.of("900.00").amount)                // autocommit: ya confirmado
        val reread = c1.balanceOf(ana)
        c1.commit()
        assertEquals(if (dialect.rereadSeesOtherCommits) Money.of("900.00") else Money.of("1000.00"), reread)
    }
}

/** PostgreSQL 17.2 de Testcontainers, contenedor único para toda la suite. */
class PostgresContainerLedgerTest : LedgerContainerContract() {
    override val dialect = PostgresLedger
    override fun container() = SharedPostgres.container
}

/** MySQL 8.4.3 de Testcontainers, contenedor único para toda la suite. */
class MysqlContainerLedgerTest : LedgerContainerContract() {
    override val dialect = MysqlLedger
    override fun container() = SharedMysql.container
}
