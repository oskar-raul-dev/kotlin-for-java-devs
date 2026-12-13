package dev.raul.oskar.learning.kotlin.boot27

import org.springframework.http.HttpStatus
import java.math.BigDecimal

/**
 * Los mismos errores de dominio que `09-spring/boot`. En Spring 5.3 el 422 es `UNPROCESSABLE_ENTITY` (Spring 7 lo
 * renombró `UNPROCESSABLE_CONTENT`, como el RFC 9110).
 */
sealed class BankException(message: String, val status: HttpStatus, val type: String) : RuntimeException(message) {
    class AccountNotFound(val account: String) :
        BankException("la cuenta $account no existe", HttpStatus.NOT_FOUND, "account-not-found")

    class InsufficientFunds(val account: String, val available: BigDecimal) :
        BankException("la cuenta $account no tiene fondos suficientes (disponible: $available)", HttpStatus.UNPROCESSABLE_ENTITY, "insufficient-funds")

    class LimitExceeded(val limit: BigDecimal) :
        BankException("el monto supera el límite por transferencia de $limit", HttpStatus.UNPROCESSABLE_ENTITY, "limit-exceeded")

    class CurrencyMismatch(val from: String, val to: String) :
        BankException("monedas distintas: $from y $to", HttpStatus.UNPROCESSABLE_ENTITY, "currency-mismatch")

    class SameAccount(val account: String) :
        BankException("origen y destino son la misma cuenta ($account)", HttpStatus.UNPROCESSABLE_ENTITY, "same-account")
}
