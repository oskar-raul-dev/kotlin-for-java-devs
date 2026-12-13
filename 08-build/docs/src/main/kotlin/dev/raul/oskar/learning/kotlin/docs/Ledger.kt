package dev.raul.oskar.learning.kotlin.docs

/**
 * El puerto del ledger del Banco: lo que la aplicación necesita, sin decir cómo se guarda (JDBC, JPA, Exposed…).
 *
 * Las implementaciones deben registrar cada transferencia como un asiento de doble partida.
 */
interface LedgerPort {
    /**
     * El saldo de una cuenta.
     *
     * @param account el número de cuenta (`ACC-…`).
     * @return el saldo, o `null` si la cuenta no existe.
     */
    fun balance(account: String): Money?

    /**
     * Mueve [amount] de [from] a [to] en un solo asiento.
     *
     * @return el id del asiento creado.
     * @throws IllegalStateException si el origen no tiene saldo suficiente.
     * @sample dev.raul.oskar.learning.kotlin.docs.samples.LedgerSamples.transfer
     */
    fun transfer(from: String, to: String, amount: Money): Long
}

/**
 * Un ledger en memoria, para pruebas y ejemplos.
 *
 * @constructor abre las cuentas con sus saldos iniciales.
 */
class InMemoryLedger(opening: Map<String, Money>) : LedgerPort {
    private val balances = opening.toMutableMap()
    private var lastEntry = 0L

    override fun balance(account: String): Money? = balances[account]

    override fun transfer(from: String, to: String, amount: Money): Long {
        val source = checkNotNull(balances[from]) { "no existe $from" }
        val target = checkNotNull(balances[to]) { "no existe $to" }
        check(source.amount >= amount.amount) { "saldo insuficiente en $from" }
        balances[from] = Money(source.amount - amount.amount, source.currency)
        balances[to] = target + amount
        return ++lastEntry
    }
}
