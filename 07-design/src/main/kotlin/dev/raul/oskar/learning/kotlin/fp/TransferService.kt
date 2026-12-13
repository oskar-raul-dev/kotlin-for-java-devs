package dev.raul.oskar.learning.kotlin.fp

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.raise.ensureNotNull
import arrow.core.raise.withError
import dev.raul.oskar.learning.kotlin.cases.Money
import java.io.IOException
import java.math.BigDecimal
import java.util.Currency

data class Account(val id: AccountId, val balance: Money, val frozen: Boolean = false)

data class TransferReceipt(val entryId: Long, val debited: Money, val credited: Money)

/** Un cliente de tasas "de Java": lanza `IOException`. La frontera con `Either` está en el servicio (`Either.catch`). */
fun interface FxClient {
    @Throws(IOException::class)
    fun rate(from: Currency, to: Currency): BigDecimal
}

/**
 * El `TransferService` del Banco devolviendo `Either<BankError, TransferReceipt>` en vez de lanzar `BankException`.
 * Dentro de `either { }`, cada paso se escribe en estilo directo: `bind()` desenvuelve o corta, `ensure` y
 * `ensureNotNull` cortan con su error. Al final, una sola función decide qué hacer con el resultado (`respond`).
 */
class FunctionalTransferService(initial: List<Account>, private val fx: FxClient) {
    private val accounts = initial.associateBy { it.id }.toMutableMap()
    private var nextEntry = 1L

    fun balance(id: AccountId): Money? = accounts[id]?.balance

    fun transfer(raw: RawTransferRequest): Either<BankError, TransferReceipt> = either {
        val request = withError(BankError::Invalid) { validateAll(raw).bind() }
        val source = ensureNotNull(accounts[request.from]) { BankError.AccountNotFound(request.from) }
        val target = ensureNotNull(accounts[request.to]) { BankError.AccountNotFound(request.to) }
        ensure(!source.frozen) { BankError.AccountFrozen(source.id) }
        ensure(!target.frozen) { BankError.AccountFrozen(target.id) }
        val debit = convert(request.amount, source.balance.currency).bind()
        ensure(source.balance >= debit) { BankError.InsufficientFunds(source.balance, debit) }
        val credit = convert(request.amount, target.balance.currency).bind()
        accounts[source.id] = source.copy(balance = source.balance - debit)
        accounts[target.id] = target.copy(balance = target.balance + credit)
        TransferReceipt(nextEntry++, debit, credit)
    }

    /** La frontera: la excepción del cliente se vuelve un valor aquí, y en ningún otro lado. */
    private fun convert(amount: Money, to: Currency): Either<BankError.FxUnavailable, Money> =
        if (amount.currency == to) Either.Right(amount)
        else Either.catch { fx.rate(amount.currency, to) }
            .mapLeft { BankError.FxUnavailable("${amount.currency}/$to", it.message) }
            .map { Money.of(amount.amount * it, to) }

    /** Código HTTP y cuerpo: `fold` obliga a tratar los dos lados. */
    fun respond(raw: RawTransferRequest): Pair<Int, String> =
        transfer(raw).fold({ it.httpStatus() to it.toString() }, { 201 to "entry=${it.entryId} debited=${it.debited}" })
}

/**
 * La trampa: una excepción que se lanza dentro de `either { }` **no** se convierte en `Left`; sale del bloque como
 * cualquier excepción. Solo lo que pasa por `raise`/`ensure`/`bind` es un error tipado.
 */
fun unsafeParse(raw: String): Either<FieldError, BigDecimal> = either {
    BigDecimal(raw)                                   // NumberFormatException se escapa
}
