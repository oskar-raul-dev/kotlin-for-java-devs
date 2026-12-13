package dev.raul.oskar.learning.kotlin.webflux

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.springframework.stereotype.Component
import java.math.BigDecimal

data class Account(val id: String, val currency: String, val balance: BigDecimal)
data class Entry(val id: Long, val from: String, val to: String, val amount: BigDecimal)

class AccountNotFound(val account: String) : RuntimeException("la cuenta $account no existe")
class InsufficientFunds(val account: String) : RuntimeException("la cuenta $account no tiene fondos suficientes")

/**
 * El ledger en memoria con funciones `suspend` y un `Mutex` de corrutinas: en un servidor reactivo no se bloquea un hilo
 * del *event loop* esperando un lock (`synchronized` lo haría). Cuentas inventadas del caso.
 */
@Component
class SuspendLedger {
    private val mutex = Mutex()
    private val accounts = mutableMapOf(
        "ACC-00001234-82" to Account("ACC-00001234-82", "USD", BigDecimal("1000.00")),
        "ACC-00005678-39" to Account("ACC-00005678-39", "USD", BigDecimal("250.00")),
    )
    private var lastId = 0L

    suspend fun find(id: String): Account? = mutex.withLock { accounts[id] }

    suspend fun transfer(from: String, to: String, amount: BigDecimal): Entry = mutex.withLock {
        val source = accounts[from] ?: throw AccountNotFound(from)
        val target = accounts[to] ?: throw AccountNotFound(to)
        if (source.balance < amount) throw InsufficientFunds(from)
        accounts[from] = source.copy(balance = source.balance - amount)
        accounts[to] = target.copy(balance = target.balance + amount)
        Entry(++lastId, from, to, amount)
    }
}
