package dev.raul.oskar.learning.kotlin.inline

import java.util.concurrent.locks.ReentrantLock

/**
 * Saldos del Banco en memoria con los tipos de valor. Las funciones públicas que reciben `Cents` o `AccountId` se
 * compilan con un nombre alterado (`credit-<hash>`) y parámetros `String`/`long`: así no chocan con una sobrecarga
 * que reciba un `String` y un `long` de verdad, y por eso Java no las puede llamar por su nombre.
 */
class InMemoryLedger {
    private val lock = ReentrantLock()
    private val balances = mutableMapOf<AccountId, Cents>()   // aquí sí se boxean: es un Map genérico

    fun open(account: AccountId, initial: Cents = Cents.ZERO) = guarded(lock) {
        require(account !in balances) { "la cuenta ya existe: $account" }
        balances[account] = initial
    }

    fun balance(account: AccountId): Cents = guarded(lock) { balances.getValue(account) }

    fun credit(account: AccountId, amount: Cents) = guarded(lock) {
        balances[account] = balances.getValue(account) + amount
    }

    /** Transfiere y devuelve el nuevo saldo de origen; sin fondos, falla y no cambia nada. */
    fun transfer(from: AccountId, to: AccountId, amount: Cents): Cents = guarded(lock) {
        require(!amount.isNegative && amount != Cents.ZERO) { "monto inválido: $amount" }
        val source = balances.getValue(from)
        check(source >= amount) { "fondos insuficientes en $from: $source < $amount" }
        balances[from] = source - amount
        balances[to] = balances.getValue(to) + amount
        balances.getValue(from)
    }

    /** Un `Cents?` ya no es un `long`: en la firma de la JVM es el objeto `Cents` (boxeado). */
    fun creditIfPresent(account: AccountId, amount: Cents?): Boolean {
        if (amount == null) return false
        credit(account, amount)
        return true
    }

    fun snapshot(): Map<AccountId, Cents> = guarded(lock) { balances.toMap() }
}

/**
 * Return no local: el `return` dentro de la lambda de `forEach` (que es `inline`) sale de `firstOverdrawn`, no solo
 * de la lambda. En Java, un `return` dentro de una lambda sale solo de la lambda.
 */
fun firstOverdrawn(balances: Map<AccountId, Cents>): AccountId? {
    balances.forEach { (account, cents) -> if (cents.isNegative) return account }
    return null
}

/** Return local con etiqueta: `return@forEach` es el `continue` de la lambda. */
fun overdrawnAccounts(balances: Map<AccountId, Cents>): List<AccountId> {
    val result = mutableListOf<AccountId>()
    balances.forEach { (account, cents) ->
        if (!cents.isNegative) return@forEach
        result += account
    }
    return result
}

/**
 * `break` y `continue` dentro de una lambda inline [2.2]: el `let` está dentro del `for`, y `break` corta el `for`.
 * Antes de 2.2 había que sacar la lógica de la lambda o usar una bandera.
 */
fun postUntilLimit(amounts: List<Cents>, limit: Cents): Cents {
    var total = Cents.ZERO
    for (amount in amounts) {
        amount.let {
            if (it == Cents.ZERO) continue
            if (total + it > limit) break
            total += it
        }
    }
    return total
}
