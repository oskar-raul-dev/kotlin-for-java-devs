package dev.raul.oskar.learning.kotlin.fp

import arrow.core.NonEmptyList
import dev.raul.oskar.learning.kotlin.cases.Money

// Los errores del Banco como valores: un tipo sellado en vez de una jerarquía de excepciones. El `when` sobre ellos es
// exhaustivo (la traducción a HTTP no puede olvidar un caso) y la firma `Either<BankError, T>` dice que puede fallar.

/** Un problema de un campo de la solicitud: se acumulan todos. */
sealed interface FieldError {
    data class InvalidAccountId(val raw: String) : FieldError
    data class InvalidAmount(val raw: String) : FieldError
    data class UnsupportedCurrency(val raw: String) : FieldError
    data object SameAccount : FieldError
}

/** Lo que puede salir mal en una transferencia. `Invalid` lleva TODOS los errores de la solicitud (nunca una lista vacía). */
sealed interface BankError {
    data class Invalid(val errors: NonEmptyList<FieldError>) : BankError
    data class AccountNotFound(val id: AccountId) : BankError
    data class AccountFrozen(val id: AccountId) : BankError
    data class InsufficientFunds(val available: Money, val requested: Money) : BankError
    data class FxUnavailable(val pair: String, val cause: String?) : BankError
}

/** La traducción a HTTP, en un solo `when` exhaustivo (la misma tabla que el ⚡ de `01 · exceptions`). */
fun BankError.httpStatus(): Int = when (this) {
    is BankError.Invalid -> 400
    is BankError.AccountNotFound -> 404
    is BankError.AccountFrozen -> 423
    is BankError.InsufficientFunds -> 422
    is BankError.FxUnavailable -> 503
}
