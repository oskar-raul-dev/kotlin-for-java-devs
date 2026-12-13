package dev.raul.oskar.learning.kotlin.mvc

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import org.springframework.data.jpa.repository.JpaRepository
import java.io.Serializable
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "account")
class Account(
    @Id val id: String,
    @Column(nullable = false, length = 3) val currency: String,
    @Column(nullable = false, precision = 14, scale = 2) var balance: BigDecimal,
    @Version var version: Long = 0,
)

@Entity
@Table(name = "journal_entry")
class JournalEntry(
    @Column(name = "idempotency_key", nullable = false, unique = true) val idempotencyKey: String,
    @Column(name = "request_hash", nullable = false) val requestHash: String,
    @Column(name = "from_account", nullable = false) val from: String,
    @Column(name = "to_account", nullable = false) val to: String,
    @Column(nullable = false, precision = 14, scale = 2) val amount: BigDecimal,
    @Column(nullable = false, length = 3) val currency: String,
    @Column(name = "created_at", nullable = false) val createdAt: Instant,
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null,
)

interface AccountRepository : JpaRepository<Account, String>

interface JournalEntryRepository : JpaRepository<JournalEntry, Long> {
    fun findByIdempotencyKey(key: String): JournalEntry?
}

/**
 * Lo que se cachea: una vista **inmutable y Serializable**, nunca la entidad (una entidad administrada está ligada a
 * su sesión). Serializable porque el nivel off-heap de EhCache guarda bytes, fuera del heap.
 */
data class AccountDto(val id: String, val currency: String, val balance: BigDecimal) : Serializable

data class TransferDto(val entryId: Long, val from: String, val to: String, val amount: BigDecimal, val currency: String)

fun JournalEntry.toDto() = TransferDto(id!!, from, to, amount, currency)
