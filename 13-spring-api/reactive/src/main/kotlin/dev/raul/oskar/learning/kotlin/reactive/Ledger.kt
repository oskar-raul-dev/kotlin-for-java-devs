package dev.raul.oskar.learning.kotlin.reactive

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Version
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.math.BigDecimal
import java.time.Instant

/**
 * Spring Data R2DBC: filas, no entidades administradas. Sin carga perezosa, sin cascadas, sin *dirty checking*: para
 * guardar un cambio hay que llamar `save`. `data class` está bien aquí (no hay proxies), y `@Version` sigue dando el
 * bloqueo optimista.
 *
 * La versión es `Long?` a propósito. Con `Long` (un `long` primitivo en la JVM), Spring Data toma una versión `0` como
 * "entidad nueva", y `save()` hace un INSERT que choca con la clave primaria (medido: `DuplicateKeyException` en
 * `account_pkey` con las cuentas de la semilla, que tienen versión 0). Con `Long?`, solo `null` es nueva.
 */
@Table("account")
data class Account(@Id val id: String, val currency: String, val balance: BigDecimal, @Version val version: Long?)

@Table("journal_entry")
data class JournalEntry(
    @Id val id: Long? = null,
    @Column("idempotency_key") val idempotencyKey: String,
    @Column("request_hash") val requestHash: String,
    @Column("from_account") val from: String,
    @Column("to_account") val to: String,
    val amount: BigDecimal,
    val currency: String,
    @Column("created_at") val createdAt: Instant,
)

/** `suspend` y `Flow` en vez de `Mono` y `Flux`, con `findById` que devuelve `T?`. */
interface AccountRepository : CoroutineCrudRepository<Account, String>

interface JournalEntryRepository : CoroutineCrudRepository<JournalEntry, Long> {
    suspend fun findByIdempotencyKey(key: String): JournalEntry?
}

data class AccountDto(val id: String, val currency: String, val balance: BigDecimal)
data class TransferDto(val entryId: Long, val from: String, val to: String, val amount: BigDecimal, val currency: String)
data class FxDto(val from: String, val to: String, val rate: BigDecimal)

fun JournalEntry.toDto() = TransferDto(id!!, from, to, amount, currency)
