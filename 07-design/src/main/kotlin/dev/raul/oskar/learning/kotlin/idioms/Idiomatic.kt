package dev.raul.oskar.learning.kotlin.idioms

import dev.raul.oskar.learning.kotlin.cases.Money

// Las mismas ideas de JavaStyle.kt escritas como las aprobaría un equipo Kotlin.

/** Función de extensión de nivel superior en vez de `MoneyUtils.format(m)`: se lee `money.format()`. */
fun Money.format(): String = "${currency.symbol} ${amount.toPlainString()}"

/** El estado como tipo sellado: o está abierta, o congelada (con motivo), o cerrada. No hay combinaciones imposibles. */
sealed interface AccountStatus {
    data object Open : AccountStatus
    data class Frozen(val reason: String) : AccountStatus
    data object Closed : AccountStatus
}

/** `when` exhaustivo: si mañana aparece un estado nuevo, esto deja de compilar hasta cubrirlo. */
fun AccountStatus.canDebit(): Boolean = when (this) {
    AccountStatus.Open -> true
    is AccountStatus.Frozen -> false
    AccountStatus.Closed -> false
}

/** La lista se copia al exponerla: el que lee tiene una foto, no una ventana a la lista del dueño. */
class Watchlist {
    private val items = mutableListOf<String>()
    val symbols: List<String> get() = items.toList()
    fun add(symbol: String) {
        items += symbol
    }
}

/** `T?` y el operador Elvis en vez de `Optional`. */
class Accounts(private val byId: Map<String, Money>) {
    fun find(id: String): Money? = byId[id]
    fun balanceOrZero(id: String): Money = find(id) ?: Money.zero()
}

/**
 * `require` = culpa del que llama (`IllegalArgumentException`); `check` = el estado no permite la operación
 * (`IllegalStateException`). Quien atrapa sabe si reintentar, corregir la solicitud o avisar.
 */
fun debit(balance: Money, amount: Money, status: AccountStatus): Money {
    require(amount.isPositive) { "el monto debe ser positivo: $amount" }
    check(status.canDebit()) { "la cuenta no admite débitos: $status" }
    return balance - amount
}

/**
 * Parámetros con nombre y valores por defecto en vez de un Builder: `TransferRequest(from = …, to = …, amount = …)`.
 * La validación del `init` corre siempre, cosa que un Builder olvidado no garantiza.
 */
data class TransferRequest(
    val from: String,
    val to: String,
    val amount: Money,
    val memo: String = "",
    val urgent: Boolean = false,
) {
    init {
        require(from != to) { "origen y destino iguales: $from" }
    }
}
