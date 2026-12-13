package dev.raul.oskar.learning.kotlin.springdata

import org.springframework.data.repository.findByIdOrNull
import org.springframework.orm.ObjectOptimisticLockingFailureException
import org.springframework.resilience.annotation.Retryable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronizationManager
import java.math.BigDecimal
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicInteger

class InsufficientFunds(account: String) : RuntimeException("sin fondos en $account")
class AccountNotFound(account: String) : RuntimeException("no existe $account")

/**
 * La transferencia como un asiento de doble partida, en una transacción de Spring (`@Transactional`, que
 * `kotlin-spring` deja aplicar abriendo la clase). Dirty checking: los saldos se modifican en las entidades y Hibernate
 * escribe al confirmar.
 */
@Service
class LedgerService(private val accounts: AccountRepository, private val entries: JournalEntryRepository) {

    @Transactional
    fun transfer(key: String, from: String, to: String, amount: BigDecimal, bookedOn: LocalDate = LocalDate.of(2026, 10, 7)): Long {
        val source = accounts.findByIdOrNull(from) ?: throw AccountNotFound(from)
        val target = accounts.findByIdOrNull(to) ?: throw AccountNotFound(to)
        if (source.balance < amount) throw InsufficientFunds(from)
        source.balance -= amount
        target.balance += amount
        val entry = JournalEntry(key, "Transferencia $from → $to", bookedOn).apply {
            post(from, 'C', amount)
            post(to, 'D', amount)
        }
        return entries.save(entry).id!!
    }

    /**
     * El reintento ante el conflicto de `@Version` (`@Retryable` del **núcleo** de Spring 7, sin Spring Retry) va en
     * otro bean, [RetryingTransfers], porque tiene que envolver a la transacción entera: cada intento es una
     * transacción nueva.
     */
    fun activeTransaction(): Boolean = TransactionSynchronizationManager.isActualTransactionActive()

    /** La trampa: `@Transactional` en un método llamado desde la misma clase no pasa por el proxy. */
    fun callsTransactionalInternally(): Boolean = insideTransactional()

    @Transactional
    fun insideTransactional(): Boolean = TransactionSynchronizationManager.isActualTransactionActive()
}

/**
 * Un contador de intentos para ver el reintento. No es `var attempts … private set`: `kotlin-spring` abre la clase
 * (`@Service`) **y sus miembros**, y Kotlin prohíbe un setter privado en una propiedad abierta ("Private setters for
 * open properties are prohibited", medido al compilar). Un `AtomicInteger` en un `val` resuelve las dos cosas.
 */
@Service
class RetryingTransfers(private val ledger: LedgerService) {
    val attempts = AtomicInteger()

    @Retryable(includes = [ObjectOptimisticLockingFailureException::class], maxRetries = 20, delay = 5, jitter = 10)
    fun transfer(key: String, from: String, to: String, amount: BigDecimal): Long {
        attempts.incrementAndGet()
        return ledger.transfer(key, from, to, amount)
    }
}
