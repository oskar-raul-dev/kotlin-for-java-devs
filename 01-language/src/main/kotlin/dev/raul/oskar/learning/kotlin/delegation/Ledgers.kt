package dev.raul.oskar.learning.kotlin.delegation

import dev.raul.oskar.learning.kotlin.basics.Money

/** Un movimiento del Banco: cuenta, monto con signo (débito positivo) y glosa. */
data class Entry(val account: String, val amount: Money, val memo: String)

interface Ledger {
    fun post(entry: Entry)
    fun postAll(entries: List<Entry>)
    fun balance(account: String): Money
}

/** Implementación simple. `postAll` llama a `post` de ESTA clase: eso importa para la trampa de [AuditedLedger]. */
class SimpleLedger : Ledger {
    private val balances = mutableMapOf<String, Money>()

    override fun post(entry: Entry) {
        balances[entry.account] = balance(entry.account) + entry.amount
    }

    override fun postAll(entries: List<Entry>) = entries.forEach { post(it) }

    override fun balance(account: String): Money = balances[account] ?: Money.zero()
}

/**
 * Decorador con delegación de clase: `by inner` genera `postAll` y `balance` que reenvían a `inner`, y solo se escribe
 * lo que cambia. En Java es el decorador que reenvía cada método a mano (o el `@Delegate` de Lombok).
 *
 * Trampa: no es herencia. `postAll` se reenvía a `inner`, y dentro de `inner` el `this.post(...)` es el de `inner`, no
 * este: los movimientos que llegan por `postAll` NO quedan auditados. [AuditedLedgerFixed] lo corrige.
 */
class AuditedLedger(private val inner: Ledger, private val audit: MutableList<String>) : Ledger by inner {
    override fun post(entry: Entry) {
        audit += "${entry.account} ${entry.amount} ${entry.memo}"
        inner.post(entry)
    }
}

/** La corrección: sobrescribir también `postAll` para que pase por el `post` auditado. */
class AuditedLedgerFixed(private val inner: Ledger, private val audit: MutableList<String>) : Ledger by inner {
    override fun post(entry: Entry) {
        audit += "${entry.account} ${entry.amount} ${entry.memo}"
        inner.post(entry)
    }

    override fun postAll(entries: List<Entry>) = entries.forEach { post(it) }
}

/**
 * Trampa: el delegado se fija al construir. `by target` guarda el valor INICIAL del parámetro en un campo oculto;
 * cambiar `target` después no cambia a quién se reenvía.
 */
class SwitchableLedger(var target: Ledger) : Ledger by target
