package dev.raul.oskar.learning.kotlin.boot27

import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id
import javax.persistence.Table
import javax.persistence.Version

/**
 * El ledger con Spring Data JPA y Hibernate 5.6: `javax.persistence`, no `jakarta.persistence`. Las entidades no son
 * `data class` y el plugin `kotlin-jpa` les da el constructor vacío (como en `04-data/jpa`).
 */
@Entity
@Table(name = "account")
class AccountEntity(
    @Id val id: String,
    @Column(nullable = false, length = 3) val currency: String,
    @Column(nullable = false, precision = 14, scale = 2) var balance: BigDecimal,
    @Version var version: Long = 0,
)

@Entity
@Table(name = "journal_entry")
class EntryEntity(
    @Column(name = "from_account", nullable = false) val from: String,
    @Column(name = "to_account", nullable = false) val to: String,
    @Column(nullable = false, precision = 14, scale = 2) val amount: BigDecimal,
    @Column(nullable = false, length = 3) val currency: String,
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null,
)

interface AccountRepository : JpaRepository<AccountEntity, String>
interface EntryRepository : JpaRepository<EntryEntity, Long>

data class Account(val id: String, val currency: String, val balance: BigDecimal)
data class Entry(val id: Long, val from: String, val to: String, val amount: BigDecimal, val currency: String)

/** El mismo contrato que `InMemoryLedger` de `09-spring/boot`, pero transaccional y con la base. */
@Component
class JpaLedger(private val accounts: AccountRepository, private val entries: EntryRepository) {

    @Transactional(readOnly = true)
    fun find(id: String): Account? = accounts.findByIdOrNull(id)?.let { Account(it.id, it.currency, it.balance) }

    @Transactional
    fun transfer(from: String, to: String, amount: BigDecimal): Entry {
        val source = accounts.findByIdOrNull(from) ?: throw BankException.AccountNotFound(from)
        val target = accounts.findByIdOrNull(to) ?: throw BankException.AccountNotFound(to)
        if (source.currency != target.currency) throw BankException.CurrencyMismatch(source.currency, target.currency)
        if (source.balance < amount) throw BankException.InsufficientFunds(from, source.balance)
        source.balance -= amount                      // dirty checking: Hibernate escribe al confirmar
        target.balance += amount
        val saved = entries.save(EntryEntity(from, to, amount, source.currency))
        return Entry(saved.id!!, from, to, amount, source.currency)
    }

    companion object {
        fun scaled(amount: BigDecimal): BigDecimal = amount.setScale(2, RoundingMode.HALF_EVEN)
    }
}

/** Las cuentas de `application.yml` en una base recién creada (`ddl-auto: create-drop`). */
@Configuration
class SeedConfig {
    @Bean
    fun seed(properties: BankProperties, accounts: AccountRepository) = ApplicationRunner {
        if (accounts.count() == 0L) {
            accounts.saveAll(properties.accounts.map { AccountEntity(it.id, it.currency, JpaLedger.scaled(it.balance)) })
        }
    }
}
