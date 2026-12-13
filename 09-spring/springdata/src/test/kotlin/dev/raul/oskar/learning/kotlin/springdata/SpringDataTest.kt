package dev.raul.oskar.learning.kotlin.springdata

import jakarta.persistence.EntityManager
import jakarta.persistence.EntityManagerFactory
import org.hibernate.LazyInitializationException
import org.hibernate.SessionFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory
import org.springframework.data.repository.Repository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.transaction.support.TransactionTemplate
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.math.BigDecimal
import java.util.concurrent.Executors
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Contra PostgreSQL de verdad en Testcontainers (la misma imagen que docker/postgres). `@ServiceConnection` arma el
 * `DataSource` desde el contenedor: no hace falta `@DynamicPropertySource`. Sin Docker, la clase queda SKIPPED.
 */
// ddl-auto=create (no create-drop): el contenedor se detiene antes que el contexto, y el DROP del cierre fallaría.
@SpringBootTest(properties = ["spring.jpa.hibernate.ddl-auto=create"])
@Testcontainers(disabledWithoutDocker = true)
class SpringDataTest {

    companion object {
        @Container
        @ServiceConnection
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:17.2")
    }

    @Autowired lateinit var accounts: AccountRepository
    @Autowired lateinit var entries: JournalEntryRepository
    @Autowired lateinit var ledger: LedgerService
    @Autowired lateinit var retrying: RetryingTransfers
    @Autowired lateinit var statements: StatementQueries
    @Autowired lateinit var emf: EntityManagerFactory
    @Autowired lateinit var em: EntityManager
    @Autowired lateinit var tx: TransactionTemplate
    @Autowired lateinit var jdbc: JdbcClient
    @Autowired lateinit var rates: FxRateRepository

    private val ana = "ACC-00001234-82"
    private val bea = "ACC-00005678-39"
    private val stats get() = emf.unwrap(SessionFactory::class.java).statistics
    private fun usd(v: String) = BigDecimal(v).setScale(2)

    @BeforeTest
    fun seed() {
        // SQL directo: recorrer entidades para borrarlas tocaría colecciones perezosas fuera de una transacción.
        listOf("posting", "journal_entry", "account", "fx_rate").forEach { jdbc.sql("delete from $it").update() }
        accounts.saveAll(listOf(Account(ana, "USD", usd("1000.00")), Account(bea, "USD", usd("250.00")), Account("ACC-00009012-28", "EUR", usd("500.00"))))
        stats.clear()
    }

    @Test
    fun `derived queries and findByIdOrNull`() {
        assertEquals(listOf(ana, bea), accounts.findByCurrencyOrderById("USD").map { it.id })
        assertNull(accounts.findByIdOrNull("ACC-00000000-00"))
        assertEquals(usd("1250.00"), accounts.totalIn("USD").setScale(2))
    }

    @Test
    fun `a transfer is one entry with two cascaded postings`() {
        val id = ledger.transfer("k-1", ana, bea, usd("100.00"))
        assertEquals(usd("900.00"), accounts.findByIdOrNull(ana)!!.balance)
        assertEquals(listOf('C', 'D'), entries.findWithPostingsByOrderById().single { it.id == id }.postings.map { it.direction })
    }

    @Test
    fun `a failed transfer rolls back everything`() {
        assertFailsWith<InsufficientFunds> { ledger.transfer("k-1", bea, ana, usd("300.00")) }
        assertEquals(usd("250.00"), accounts.findByIdOrNull(bea)!!.balance)
        assertEquals(0, entries.count())
    }

    @Test
    fun `N plus one without an entity graph, one query with it`() {
        (1..5).forEach { ledger.transfer("k-$it", ana, bea, usd("$it.00")) }
        stats.clear()
        tx.execute { entries.findAllByOrderById().forEach { it.postings.size } }
        assertEquals(6L, stats.prepareStatementCount)                 // 1 + 5: una por colección
        stats.clear()
        entries.findWithPostingsByOrderById().forEach { it.postings.size }
        assertEquals(1L, stats.prepareStatementCount)
    }

    @Test
    fun `with open session in view off a lazy collection outside a transaction throws`() {
        ledger.transfer("k-1", ana, bea, usd("10.00"))
        val entry = entries.findAllByOrderById().single()               // la transacción del repositorio ya cerró
        assertFailsWith<LazyInitializationException> { entry.postings.size }
    }

    @Test
    fun `Transactional on a method called from the same class does nothing`() {
        assertTrue(ledger.insideTransactional())                        // por el proxy: hay transacción
        assertFalse(ledger.callsTransactionalInternally())              // llamada interna: no pasa por el proxy
        assertFalse(ledger.activeTransaction())
    }

    @Test
    fun `optimistic locking conflicts are retried by the core Retryable`() {
        val pool = Executors.newFixedThreadPool(8)
        val futures = (1..20).map { i -> pool.submit<Long> { retrying.transfer("k-$i", ana, bea, usd("1.00")) } }
        futures.forEach { it.get() }
        pool.shutdown()
        assertEquals(usd("980.00"), accounts.findByIdOrNull(ana)!!.balance)
        assertEquals(usd("270.00"), accounts.findByIdOrNull(bea)!!.balance)
        println("intentos para 20 transferencias: ${retrying.attempts.get()}")
        assertTrue(retrying.attempts.get() > 20)                        // hubo conflictos y se reintentaron
    }

    @Test
    fun `an interface projection selects only its columns`() {
        val views = accounts.balancesIn("USD")
        assertEquals(listOf(ana to usd("1000.00"), bea to usd("250.00")), views.map { it.id to it.balance })
    }

    @Test
    fun `JdbcClient maps rows to a data class without entities`() {
        ledger.transfer("k-1", ana, bea, usd("10.00"))
        assertEquals(listOf("D" to usd("10.00")), statements.statement(bea).map { it.direction to it.amount })
    }

    @Test
    fun `save with an assigned id selects before inserting unless a version says it is new`() {
        stats.clear()
        rates.save(FxRate("EUR", BigDecimal("1.0800")))
        assertEquals(2L, stats.prepareStatementCount)                   // sin @Version: merge = SELECT + INSERT
        stats.clear()
        accounts.save(Account("ACC-00004444-11", "USD", usd("1.00")))
        assertEquals(1L, stats.prepareStatementCount)                   // @Version nula: es nueva, persist directo
    }

    interface BadRepository : Repository<Account, String> {
        fun findByCurency(currency: String): List<Account>              // mal escrito a propósito
    }

    @Test
    fun `a misspelled derived query fails when the repository is created, not at compile time`() {
        val error = runCatching { JpaRepositoryFactory(em).getRepository(BadRepository::class.java) }.exceptionOrNull()
        assertTrue(error != null && "curency" in generateSequence(error) { it.cause }.joinToString { it.message ?: "" }, error.toString())
    }
}

/** Una entidad con id asignado y **sin** `@Version`: Spring Data no sabe si es nueva y `save` hace `merge`. */
@jakarta.persistence.Entity
@jakarta.persistence.Table(name = "fx_rate")
class FxRate(@jakarta.persistence.Id val currency: String, val rate: BigDecimal)

interface FxRateRepository : org.springframework.data.jpa.repository.JpaRepository<FxRate, String>
