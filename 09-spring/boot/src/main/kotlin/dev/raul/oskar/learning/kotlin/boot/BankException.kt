package dev.raul.oskar.learning.kotlin.boot

import org.springframework.http.HttpStatus
import java.math.BigDecimal

/**
 * Los errores de dominio, sellados: el `when` que los traduce a HTTP en [ProblemHandler] es exhaustivo, y un error
 * nuevo sin traducción no compila. Cada uno sabe su estado HTTP y su "tipo" (la URI de `ProblemDetail`, RFC 9457).
 */
sealed class BankException(message: String, val status: HttpStatus, val type: String) : RuntimeException(message) {
    class AccountNotFound(val account: String) :
        BankException("la cuenta $account no existe", HttpStatus.NOT_FOUND, "account-not-found")

    class InsufficientFunds(val account: String, val available: BigDecimal) :
        BankException("la cuenta $account no tiene fondos suficientes (disponible: $available)", HttpStatus.UNPROCESSABLE_CONTENT, "insufficient-funds")

    class LimitExceeded(val limit: BigDecimal) :
        BankException("el monto supera el límite por transferencia de $limit", HttpStatus.UNPROCESSABLE_CONTENT, "limit-exceeded")

    class CurrencyMismatch(val from: String, val to: String) :
        BankException("monedas distintas: $from y $to", HttpStatus.UNPROCESSABLE_CONTENT, "currency-mismatch")

    class SameAccount(val account: String) :
        BankException("origen y destino son la misma cuenta ($account)", HttpStatus.UNPROCESSABLE_CONTENT, "same-account")
}
