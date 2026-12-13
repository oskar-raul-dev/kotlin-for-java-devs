package dev.raul.oskar.learning.kotlin.cases

import java.math.BigDecimal
import java.util.Currency
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.cancellation.CancellationException

/**
 * Lo mínimo del Banco (docs/Casos.md, caso A) que usan las lecciones de `05-testing`: cuentas, un repositorio, un
 * cliente de tipos de cambio que se mockea y el `TransferService` que las pruebas aíslan. Cuentas inventadas.
 */
data class Account(val id: String, val currency: Currency, val balance: Money, val status: String = "OPEN") {
    init {
        require(balance.currency == currency) { "la cuenta $id es en $currency y su saldo en ${balance.currency}" }
    }
}

/** Puerto de persistencia: lo implementan un mock (lección mockk) o un fake en memoria. */
interface AccountRepository {
    fun find(id: String): Account?
    fun save(account: Account)
}

/** Cliente HTTP de tipos de cambio (en producción, remoto y lento): `suspend`, por eso `coEvery` y no `every`. */
interface FxRateClient {
    suspend fun rate(from: Currency, to: Currency): BigDecimal
}

class AccountNotFound(val id: String) : RuntimeException("cuenta inexistente: $id")
class InsufficientFunds(val id: String, val balance: Money, val requested: Money) :
    RuntimeException("saldo insuficiente en $id: $balance < $requested")
class FxUnavailable(val from: Currency, val to: Currency, cause: Throwable) :
    RuntimeException("sin tasa $from→$to: ${cause.message}", cause)

/** Comprobante de una transferencia: lo debitado en la moneda de origen y lo acreditado en la de destino. */
data class TransferReceipt(val id: String, val from: String, val to: String, val debited: Money, val credited: Money)

/** Ids de transferencia: un `object` global (lo que `mockkObject` reemplaza en una prueba). */
object IdGenerator {
    private val counter = AtomicLong()
    fun next(): String = "TRF-%06d".format(counter.incrementAndGet())
}

/**
 * La transferencia entre dos cuentas del Banco. Reglas que prueban las lecciones:
 *  - En otra moneda pide la tasa **una sola vez** y acredita el monto convertido (HALF_EVEN a la escala destino).
 *  - Una falla del cliente se traduce en [FxUnavailable] (la cancelación de la corrutina, no: se relanza).
 *  - Si algo falla, **no se guarda nada**: las dos cuentas se guardan juntas al final.
 */
class TransferService(private val accounts: AccountRepository, private val fx: FxRateClient) {

    suspend fun transfer(fromId: String, toId: String, amount: Money): TransferReceipt {
        require(amount.isPositive) { "el monto tiene que ser positivo: $amount" }
        val from = accounts.find(fromId) ?: throw AccountNotFound(fromId)
        val to = accounts.find(toId) ?: throw AccountNotFound(toId)
        require(amount.currency == from.currency) { "el monto va en la moneda de origen (${from.currency})" }
        if (from.balance < amount) throw InsufficientFunds(fromId, from.balance, amount)
        val credited = if (to.currency == from.currency) amount else amount.convert(rateOf(from.currency, to.currency), to.currency)
        val id = IdGenerator.next()
        accounts.save(from.copy(balance = from.balance - amount))
        accounts.save(to.copy(balance = to.balance + credited))
        return TransferReceipt(id, fromId, toId, amount, credited)
    }

    private suspend fun rateOf(from: Currency, to: Currency): BigDecimal = try {
        fx.rate(from, to)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw FxUnavailable(from, to, e)
    }
}
