package dev.raul.oskar.learning.kotlin.gof

import dev.raul.oskar.learning.kotlin.cases.Money

// Decorator: en Java, una clase que implementa la interfaz y reenvía a mano CADA método (gof/java/AuditedLedgerJava.java).
// En Kotlin, delegación de clase con `by`: solo se escribe lo que cambia.

/** El ledger del Banco, mínimo. */
interface Ledger {
    fun post(account: String, amount: Money)
    fun balance(account: String): Money
    fun accounts(): Set<String>
}

class InMemoryLedger : Ledger {
    private val balances = mutableMapOf<String, Money>()
    override fun post(account: String, amount: Money) {
        balances[account] = (balances[account] ?: Money.zero(amount.currency)) + amount
    }
    override fun balance(account: String): Money = balances[account] ?: Money.zero()
    override fun accounts(): Set<String> = balances.keys.toSet()
}

/** `: Ledger by inner` genera los reenvíos de `balance` y `accounts`; solo `post` se decora. */
class AuditedLedger(private val inner: Ledger, private val audit: MutableList<String>) : Ledger by inner {
    override fun post(account: String, amount: Money) {
        audit += "POST $account $amount"
        inner.post(account, amount)
    }
}
