package dev.raul.oskar.learning.kotlin.reactive

import org.springframework.cache.CacheManager
import org.springframework.cache.annotation.Cacheable
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.security.MessageDigest
import java.time.Clock
import java.time.Instant
import kotlinx.coroutines.delay

data class TransferCommand(val from: String, val to: String, val amount: BigDecimal, val currency: String) {
    fun hash(): String = MessageDigest.getInstance("SHA-256")
        .digest("$from|$to|${amount.setScale(2, RoundingMode.HALF_EVEN).toPlainString()}|$currency".toByteArray())
        .joinToString("") { "%02x".format(it) }
}

/**
 * La lectura de cuentas, cacheada en Caffeine **asíncrona**: `@Cacheable` sobre un `suspend` necesita una caché que
 * guarde el resultado de la corrutina, no la corrutina (el `CacheManager` de `Config.kt` está en modo asíncrono).
 */
@Service
class AccountQueries(private val accounts: AccountRepository) {
    @Cacheable("accounts")
    suspend fun find(id: String): AccountDto =
        accounts.findById(id)?.let { AccountDto(it.id, it.currency, it.balance) } ?: throw BankException.AccountNotFound(id)
}

/**
 * La transferencia con idempotencia en una transacción de R2DBC: `@Transactional` sobre un `suspend` funciona, porque
 * la transacción viaja en el contexto (de Reactor y de la corrutina), no en el hilo. Sin *dirty checking*: cada cambio
 * es un `save` explícito.
 */
@Service
class TransferService(
    private val accounts: AccountRepository,
    private val entries: JournalEntryRepository,
    private val properties: BankProperties,
    private val clock: Clock,
    private val cacheManager: CacheManager,
) {
    @Transactional
    suspend fun transfer(key: String, command: TransferCommand): TransferDto {
        val hash = command.hash()
        entries.findByIdempotencyKey(key)?.let { existing ->
            if (existing.requestHash != hash) throw BankException.KeyReused(key)
            return existing.toDto()
        }
        val amount = command.amount.setScale(2, RoundingMode.HALF_EVEN)
        if (amount > properties.maxTransfer) throw BankException.LimitExceeded(properties.maxTransfer)
        val source = accounts.findById(command.from) ?: throw BankException.AccountNotFound(command.from)
        val target = accounts.findById(command.to) ?: throw BankException.AccountNotFound(command.to)
        if (source.currency != command.currency || target.currency != command.currency) throw BankException.CurrencyMismatch()
        if (source.balance < amount) throw BankException.InsufficientFunds(source.id, source.balance)
        accounts.save(source.copy(balance = source.balance - amount))
        accounts.save(target.copy(balance = target.balance + amount))
        val saved = entries.save(JournalEntry(idempotencyKey = key, requestHash = hash, from = source.id, to = target.id,
            amount = amount, currency = command.currency, createdAt = Instant.now(clock)))
        cacheManager.getCache("accounts")?.run { evict(source.id); evict(target.id) }
        return saved.toDto()
    }
}

/**
 * El reintento envuelve a la transacción entera. Escrito a mano con `delay` (no bloquea el *event loop*): ver la prueba
 * `the core Retryable … suspend` para lo que hace `@Retryable` con una función `suspend`.
 */
@Service
class TransferFacade(private val service: TransferService) {
    suspend fun transfer(key: String, command: TransferCommand): TransferDto {
        repeat(5) { attempt ->
            try {
                return service.transfer(key, command)
            } catch (e: OptimisticLockingFailureException) {
                delay(10L * (attempt + 1))
            } catch (e: DataIntegrityViolationException) {
                delay(10L * (attempt + 1))
            }
        }
        return service.transfer(key, command)
    }
}
