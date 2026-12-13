package dev.raul.oskar.learning.kotlin.boot

import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.concurrent.atomic.AtomicLong

/** Una cuenta del Banco (docs/Casos.md, caso A). Montos con la escala de la moneda (2 para USD y EUR), HALF_EVEN. */
data class Account(val id: String, val currency: String, val balance: BigDecimal)

/** Un asiento de transferencia ya registrado. */
data class Entry(val id: Long, val from: String, val to: String, val amount: BigDecimal, val currency: String)

/**
 * El ledger en memoria: el puerto que la lección `springdata` implementa con la base. Inyectado por constructor en
 * [TransferService]. `@Component` lo vuelve un bean; `kotlin-spring` lo abre (no es `final`).
 */
@Component
class InMemoryLedger(properties: BankProperties) {
    private val accounts = properties.accounts.associate { it.id to Account(it.id, it.currency, scaled(it.balance)) }.toMutableMap()
    private val entries = mutableListOf<Entry>()
    private val ids = AtomicLong()

    @Synchronized
    fun find(id: String): Account? = accounts[id]

    /** Mueve el saldo y registra el asiento, o lanza un [BankException]. Todo o nada (un solo lock). */
    @Synchronized
    fun transfer(from: String, to: String, amount: BigDecimal): Entry {
        val source = accounts[from] ?: throw BankException.AccountNotFound(from)
        val target = accounts[to] ?: throw BankException.AccountNotFound(to)
        if (source.currency != target.currency) throw BankException.CurrencyMismatch(source.currency, target.currency)
        if (source.balance < amount) throw BankException.InsufficientFunds(from, source.balance)
        accounts[from] = source.copy(balance = source.balance - amount)
        accounts[to] = target.copy(balance = target.balance + amount)
        return Entry(ids.incrementAndGet(), from, to, amount, source.currency).also { entries += it }
    }

    @Synchronized
    fun entries(): List<Entry> = entries.toList()

    companion object {
        fun scaled(amount: BigDecimal): BigDecimal = amount.setScale(2, RoundingMode.HALF_EVEN)
    }
}
