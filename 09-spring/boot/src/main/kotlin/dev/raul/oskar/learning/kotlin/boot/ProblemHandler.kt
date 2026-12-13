package dev.raul.oskar.learning.kotlin.boot

import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.net.URI

/**
 * Errores → HTTP con `ProblemDetail` (RFC 9457): `type`, `title`, `status`, `detail` y propiedades propias. Los de
 * dominio salen de [BankException] (cada uno sabe su estado); los de validación, con **todos** los campos inválidos en
 * `errors` (no solo el primero).
 */
@RestControllerAdvice
class ProblemHandler : ResponseEntityExceptionHandler() {

    @ExceptionHandler(BankException::class)
    fun bank(e: BankException): ProblemDetail = ProblemDetail.forStatusAndDetail(e.status, e.message ?: "").apply {
        type = URI.create("https://bank.example/problems/${e.type}")
        title = e.type
        when (e) {                                           // exhaustivo: BankException es sellada
            is BankException.InsufficientFunds -> setProperty("available", e.available)
            is BankException.LimitExceeded -> setProperty("limit", e.limit)
            is BankException.AccountNotFound -> setProperty("account", e.account)
            is BankException.CurrencyMismatch, is BankException.SameAccount -> Unit
        }
    }

    @ExceptionHandler(UnsupportedCurrency::class)
    fun currency(e: UnsupportedCurrency): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message ?: "").apply { title = "unsupported-currency" }

    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "la transferencia tiene ${ex.errorCount} errores").apply {
            title = "invalid-transfer"
            setProperty("errors", ex.bindingResult.fieldErrors.map { mapOf("field" to it.field, "message" to it.defaultMessage) }.sortedBy { it["field"] })
        }
        return ResponseEntity.badRequest().body(problem)
    }
}
