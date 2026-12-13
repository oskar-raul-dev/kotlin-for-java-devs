package dev.raul.oskar.learning.kotlin.springdata

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.math.BigDecimal
import java.time.LocalDate

/**
 * El ledger del Banco como entidades JPA (las reglas de `04-data/jpa` siguen valiendo: no son `data class`, `kotlin-jpa`
 * da el constructor vacío y `all-open` las abre para los proxies). `@Version` hace el bloqueo optimista.
 */
@Entity
@Table(name = "account")
class Account(
    @Id val id: String,
    @Column(nullable = false, length = 3) val currency: String,
    @Column(nullable = false, precision = 14, scale = 2) var balance: BigDecimal,
    @Version var version: Long? = null,
)

/** Un asiento con sus postings: `cascade` los guarda con él y `orphanRemoval` borra los que se quitan de la lista. */
@Entity
@Table(name = "journal_entry")
class JournalEntry(
    @Column(name = "idempotency_key", nullable = false, unique = true) val idempotencyKey: String,
    @Column(nullable = false) val description: String,
    @Column(name = "booked_on", nullable = false) val bookedOn: LocalDate,
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null,
) {
    @OneToMany(mappedBy = "entry", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    val postings: MutableList<Posting> = mutableListOf()

    fun post(accountId: String, direction: Char, amount: BigDecimal) {
        postings += Posting(this, accountId, direction, amount)
    }
}

@Entity
@Table(name = "posting")
class Posting(
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "entry_id") val entry: JournalEntry,
    @Column(name = "account_id", nullable = false) val accountId: String,
    @Column(nullable = false) val direction: Char,
    @Column(nullable = false, precision = 14, scale = 2) val amount: BigDecimal,
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null,
)
