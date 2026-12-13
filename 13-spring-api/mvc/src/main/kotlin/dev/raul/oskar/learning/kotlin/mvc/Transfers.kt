package dev.raul.oskar.learning.kotlin.mvc

import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.Cacheable
import org.springframework.cache.annotation.Caching
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.orm.ObjectOptimisticLockingFailureException
import org.springframework.resilience.annotation.Retryable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.security.MessageDigest
import java.time.Clock
import java.time.Instant

data class TransferCommand(val from: String, val to: String, val amount: BigDecimal, val currency: String) {
    /** La huella del cuerpo: la misma clave con otra huella es un error (no una repetición). */
    fun hash(): String = MessageDigest.getInstance("SHA-256")
        .digest("$from|$to|${amount.setScale(2, RoundingMode.HALF_EVEN).toPlainString()}|$currency".toByteArray())
        .joinToString("") { "%02x".format(it) }
}

/** La lectura de cuentas, cacheada en EhCache (local, con off-heap). Un bean aparte: la caché funciona por proxy. */
@Service
class AccountQueries(private val accounts: AccountRepository) {
    @Cacheable(cacheNames = ["accounts"], cacheManager = LOCAL_CACHE)
    fun find(id: String): AccountDto =
        accounts.findByIdOrNull(id)?.let { AccountDto(it.id, it.currency, it.balance) } ?: throw BankException.AccountNotFound(id)
}

/**
 * La transferencia con idempotencia, en una transacción. Si la clave ya existe: con la misma huella, se devuelve el
 * asiento original (repetición); con otra, `KeyReused`. Las dos cuentas salen de la caché local al confirmar.
 */
@Service
class TransferService(
    private val accounts: AccountRepository,
    private val entries: JournalEntryRepository,
    private val properties: BankProperties,
    private val clock: Clock,
) {
    @Transactional
    @Caching(evict = [CacheEvict(cacheNames = ["accounts"], key = "#command.from", cacheManager = LOCAL_CACHE),
        CacheEvict(cacheNames = ["accounts"], key = "#command.to", cacheManager = LOCAL_CACHE)])
    fun transfer(key: String, command: TransferCommand): TransferDto {
        val hash = command.hash()
        entries.findByIdempotencyKey(key)?.let { existing ->
            if (existing.requestHash != hash) throw BankException.KeyReused(key)
            return existing.toDto()
        }
        val amount = command.amount.setScale(2, RoundingMode.HALF_EVEN)
        if (amount > properties.maxTransfer) throw BankException.LimitExceeded(properties.maxTransfer)
        val source = accounts.findByIdOrNull(command.from) ?: throw BankException.AccountNotFound(command.from)
        val target = accounts.findByIdOrNull(command.to) ?: throw BankException.AccountNotFound(command.to)
        if (source.currency != command.currency || target.currency != command.currency) throw BankException.CurrencyMismatch()
        if (source.balance < amount) throw BankException.InsufficientFunds(source.id, source.balance)
        source.balance -= amount
        target.balance += amount
        return entries.save(JournalEntry(key, hash, source.id, target.id, amount, command.currency, Instant.now(clock))).toDto()
    }
}

/**
 * El reintento envuelve a la transacción **entera** (cada intento, una transacción nueva): ante el conflicto de
 * `@Version`, o ante la carrera de dos peticiones con la misma clave (la segunda choca con el `UNIQUE` y, al reintentar,
 * encuentra el asiento de la primera y lo devuelve).
 */
@Service
class TransferFacade(private val service: TransferService) {
    @Retryable(includes = [ObjectOptimisticLockingFailureException::class, DataIntegrityViolationException::class], maxRetries = 5, delay = 10, jitter = 10)
    fun transfer(key: String, command: TransferCommand): TransferDto = service.transfer(key, command)
}
