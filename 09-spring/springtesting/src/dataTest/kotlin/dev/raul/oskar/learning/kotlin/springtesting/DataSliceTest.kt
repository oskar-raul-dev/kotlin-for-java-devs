package dev.raul.oskar.learning.kotlin.springtesting

import dev.raul.oskar.learning.kotlin.springdata.Account
import dev.raul.oskar.learning.kotlin.springdata.AccountRepository
import dev.raul.oskar.learning.kotlin.springdata.LedgerApp
import dev.raul.oskar.learning.kotlin.springdata.LedgerService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.ApplicationContext
import org.springframework.test.context.ContextConfiguration
import org.springframework.transaction.support.TransactionSynchronizationManager
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * El *slice* de datos: JPA, repositorios y el `DataSource`, nada más. Cada prueba corre en una transacción que se
 * revierte al final (los datos no se filtran entre pruebas). Contra PostgreSQL en Testcontainers: con
 * `replace = NONE`, el slice no cambia la base por una embebida.
 */
@DataJpaTest(properties = ["spring.jpa.hibernate.ddl-auto=create", "spring.jpa.show-sql=false"])
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(classes = [LedgerApp::class])
@Testcontainers(disabledWithoutDocker = true)
class DataSliceTest {

    companion object {
        @Container
        @ServiceConnection
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:17.2")
    }

    @Autowired lateinit var accounts: AccountRepository
    @Autowired lateinit var context: ApplicationContext

    @Test
    fun `each test runs in a transaction that is rolled back`() {
        assertTrue(TransactionSynchronizationManager.isActualTransactionActive())
        accounts.save(Account("ACC-00001234-82", "USD", BigDecimal("1.00")))
        assertEquals(1, accounts.count())
    }

    @Test
    fun `the previous test left nothing behind`() {
        assertEquals(0, accounts.count())
    }

    @Test
    fun `the data slice does not load services`() {
        assertFalse(context.getBeanNamesForType(LedgerService::class.java).isNotEmpty())
    }
}
