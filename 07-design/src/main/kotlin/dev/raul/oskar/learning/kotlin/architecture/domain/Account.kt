package dev.raul.oskar.learning.kotlin.architecture.domain

import dev.raul.oskar.learning.kotlin.cases.Money
import java.util.Currency
import java.util.UUID

// El dominio: Kotlin y la stdlib, nada más (ni Spring, ni JPA, ni JDBC). Lo verifica ArchitectureTest.

/** El id como `value class`: el compilador no deja pasar un `OrderId` ni un `String` donde va un `AccountId`. */
@JvmInline
value class AccountId(val value: String) {
    init {
        require(value.matches(Regex("""ACC-\d{8}-\d{2}"""))) { "número de cuenta inválido: $value" }
    }
}

enum class AccountStatus { OPEN, FROZEN }

/** Lo que pasó en una cuenta, como datos. `eventId` permite a un consumidor reconocer un evento repetido. */
sealed interface AccountEvent {
    val eventId: String
    val account: AccountId

    data class Debited(override val account: AccountId, val amount: Money, override val eventId: String = newId()) : AccountEvent
    data class Credited(override val account: AccountId, val amount: Money, override val eventId: String = newId()) : AccountEvent
    data class Frozen(override val account: AccountId, val reason: String, override val eventId: String = newId()) : AccountEvent

    companion object {
        fun newId(): String = UUID.randomUUID().toString()
    }
}

/**
 * El agregado `Account`: sus invariantes viven aquí y no en un servicio (saldo nunca negativo, una cuenta congelada no
 * se mueve, misma moneda). El estado solo cambia por sus métodos, que además registran el evento. No es una
 * `data class` con todo público: eso sería un modelo anémico.
 */
class Account private constructor(
    val id: AccountId,
    val currency: Currency,
    balance: Money,
    status: AccountStatus,
    val version: Long,
) {
    var balance: Money = balance
        private set
    var status: AccountStatus = status
        private set

    private val pending = mutableListOf<AccountEvent>()

    fun debit(amount: Money) {
        requireValid(amount)
        check(status == AccountStatus.OPEN) { "cuenta ${id.value} no admite débitos: $status" }
        check(balance >= amount) { "fondos insuficientes en ${id.value}: $balance < $amount" }
        balance -= amount
        pending += AccountEvent.Debited(id, amount)
    }

    fun credit(amount: Money) {
        requireValid(amount)
        check(status == AccountStatus.OPEN) { "cuenta ${id.value} no admite créditos: $status" }
        balance += amount
        pending += AccountEvent.Credited(id, amount)
    }

    fun freeze(reason: String) {
        if (status == AccountStatus.FROZEN) return                       // idempotente: congelar dos veces no emite dos eventos
        status = AccountStatus.FROZEN
        pending += AccountEvent.Frozen(id, reason)
    }

    /** Los eventos nuevos desde la última vez; quien guarda el agregado los manda al outbox. */
    fun pullEvents(): List<AccountEvent> = pending.toList().also { pending.clear() }

    private fun requireValid(amount: Money) {
        require(amount.isPositive) { "el monto debe ser positivo: $amount" }
        require(amount.currency == currency) { "moneda ${amount.currency} en una cuenta en $currency" }
    }

    companion object {
        fun open(id: AccountId, currency: Currency): Account = Account(id, currency, Money.zero(currency), AccountStatus.OPEN, 0)

        /**
         * Reconstruir desde la persistencia (lo usa un adaptador). `internal` = visible en todo el módulo de Gradle, no
         * solo en el dominio: sin módulos separados, cualquier paquete lo ve (la trampa del temario).
         */
        internal fun restore(id: AccountId, currency: Currency, balance: Money, status: AccountStatus, version: Long): Account =
            Account(id, currency, balance, status, version)
    }
}
