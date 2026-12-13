package dev.raul.oskar.learning.kotlin.architecture

import dev.raul.oskar.learning.kotlin.architecture.adapters.InMemoryAccountRepository
import dev.raul.oskar.learning.kotlin.architecture.adapters.JdbcAccountRepository
import dev.raul.oskar.learning.kotlin.architecture.domain.Account
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountId
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountRepository
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountStatus
import dev.raul.oskar.learning.kotlin.architecture.domain.ConcurrentModification
import dev.raul.oskar.learning.kotlin.cases.Money
import java.sql.Connection
import java.sql.DriverManager
import java.util.UUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** El mismo contrato del puerto para cada adaptador: si los dos pasan, el dominio no nota cuál está detrás. */
abstract class AccountRepositoryContract {
    protected abstract val repo: AccountRepository
    private val ana = AccountId("ACC-00001234-82")

    @Test
    fun `a saved account comes back with its state`() {
        repo.save(Account.open(ana, Money.USD).apply { credit(Money.of("100.00")); freeze("revisión") })
        val loaded = repo.find(ana)!!
        assertEquals(Money.of("100.00"), loaded.balance)
        assertEquals(AccountStatus.FROZEN, loaded.status)
        assertEquals(1, loaded.version)
        assertNull(repo.find(AccountId("ACC-00000000-00")))
    }

    @Test
    fun `optimistic locking rejects a stale save`() {
        repo.save(Account.open(ana, Money.USD).apply { credit(Money.of("100.00")) })
        val first = repo.find(ana)!!
        val second = repo.find(ana)!!
        first.debit(Money.of("10.00"))
        repo.save(first)
        second.debit(Money.of("20.00"))
        assertFailsWith<ConcurrentModification> { repo.save(second) }
        assertEquals(Money.of("90.00"), repo.find(ana)!!.balance)
    }
}

class InMemoryAccountRepositoryTest : AccountRepositoryContract() {
    override val repo = InMemoryAccountRepository()
}

class JdbcAccountRepositoryTest : AccountRepositoryContract() {
    private val conn: Connection = DriverManager.getConnection("jdbc:h2:mem:arch-${UUID.randomUUID()}")
    override val repo = JdbcAccountRepository(conn).apply { createSchema() }

    @AfterTest
    fun close() = conn.close()
}
