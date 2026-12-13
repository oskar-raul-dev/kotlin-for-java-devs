package dev.raul.oskar.learning.kotlin.fp

import arrow.core.Either
import arrow.core.NonEmptyList
import arrow.core.nonEmptyListOf
import arrow.core.raise.Raise
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.raise.zipOrAccumulate
import dev.raul.oskar.learning.kotlin.cases.Money
import java.math.BigDecimal
import java.util.Currency

/** Número de cuenta del Banco (`ACC-00001234-82`): una `value class`, así no se mezcla con otro `String`. */
@JvmInline
value class AccountId(val value: String)

/** La solicitud tal como llega de una API: todo texto. */
data class RawTransferRequest(val from: String, val to: String, val amount: String, val currency: String)

/** La solicitud ya validada: tipos que no admiten valores inválidos. */
data class TransferRequest(val from: AccountId, val to: AccountId, val amount: Money)

private val accountPattern = Regex("""ACC-\d{8}-\d{2}""")
private val supported = setOf("USD", "EUR", "GBP", "MXN")

// Cada validación es una función con receptor Raise<FieldError>: escribe en estilo directo y "lanza" con ensure.
// No devuelven Either: el bloque que las llama decide si corta en el primer error o acumula.

fun Raise<FieldError>.accountId(raw: String): AccountId {
    ensure(accountPattern.matches(raw)) { FieldError.InvalidAccountId(raw) }
    return AccountId(raw)
}

fun Raise<FieldError>.currency(raw: String): Currency {
    ensure(raw in supported) { FieldError.UnsupportedCurrency(raw) }
    return Currency.getInstance(raw)
}

fun Raise<FieldError>.positiveAmount(raw: String): BigDecimal {
    val value = raw.toBigDecimalOrNull()
    ensure(value != null && value.signum() > 0 && value.scale() <= 2) { FieldError.InvalidAmount(raw) }
    return value
}

/**
 * Cortocircuito: `either { }` se detiene en el primer `ensure` que falla. Útil cuando un paso depende del anterior;
 * para validar un formulario es mala experiencia (el usuario corrige un error y aparece el siguiente).
 */
fun validateFirst(raw: RawTransferRequest): Either<FieldError, TransferRequest> = either {
    val from = accountId(raw.from)
    val to = accountId(raw.to)
    val currency = currency(raw.currency)
    val amount = positiveAmount(raw.amount)
    ensure(from != to) { FieldError.SameAccount }
    TransferRequest(from, to, Money.of(amount, currency))
}

/**
 * Acumulación: `zipOrAccumulate` corre las cuatro validaciones aunque fallen y junta todos los errores en una
 * `NonEmptyList` (lo que en Vavr era `Validation`; en Arrow 1.x, `Validated`, que ya no existe). La regla que necesita
 * dos campos válidos (origen ≠ destino) va después, con los valores ya validados.
 */
fun validateAll(raw: RawTransferRequest): Either<NonEmptyList<FieldError>, TransferRequest> = either {
    val request = zipOrAccumulate(
        { accountId(raw.from) },
        { accountId(raw.to) },
        { currency(raw.currency) },
        { positiveAmount(raw.amount) },
    ) { from, to, currency, amount -> TransferRequest(from, to, Money.of(amount, currency)) }
    ensure(request.from != request.to) { nonEmptyListOf(FieldError.SameAccount) }
    request
}
