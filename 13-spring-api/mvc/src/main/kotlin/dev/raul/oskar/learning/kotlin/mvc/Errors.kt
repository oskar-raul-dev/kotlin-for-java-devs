package dev.raul.oskar.learning.kotlin.mvc

import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingRequestHeaderException
import org.springframework.web.bind.ServletRequestBindingException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import java.math.BigDecimal

/** Los errores de dominio, sellados como en `09 · boot`, con su estado y su título (el `title` de `ProblemDetail`). */
sealed class BankException(message: String, val status: HttpStatus, val title: String) : RuntimeException(message) {
    class AccountNotFound(account: String) : BankException("la cuenta $account no existe", HttpStatus.NOT_FOUND, "account-not-found")
    class InsufficientFunds(account: String, val available: BigDecimal) :
        BankException("la cuenta $account no tiene fondos suficientes", HttpStatus.UNPROCESSABLE_CONTENT, "insufficient-funds")
    class LimitExceeded(val limit: BigDecimal) : BankException("el monto supera $limit", HttpStatus.UNPROCESSABLE_CONTENT, "limit-exceeded")
    class CurrencyMismatch : BankException("las cuentas y la transferencia no tienen la misma moneda", HttpStatus.UNPROCESSABLE_CONTENT, "currency-mismatch")
    class KeyReused(key: String) : BankException("la clave $key ya se usó con otro cuerpo", HttpStatus.UNPROCESSABLE_CONTENT, "idempotency-key-reused")
}

/** El proveedor de tipos de cambio no respondió (después de los reintentos). */
class FxUnavailable(message: String) : RuntimeException(message)

@RestControllerAdvice
class ProblemHandler : ResponseEntityExceptionHandler() {

    @ExceptionHandler(BankException::class)
    fun bank(e: BankException): ProblemDetail = ProblemDetail.forStatusAndDetail(e.status, e.message ?: "").apply {
        title = e.title
        when (e) {
            is BankException.InsufficientFunds -> setProperty("available", e.available)
            is BankException.LimitExceeded -> setProperty("limit", e.limit)
            is BankException.AccountNotFound, is BankException.CurrencyMismatch, is BankException.KeyReused -> Unit
        }
    }

    /** Agotados los reintentos, o con el circuit breaker abierto (no se llama al proveedor): 503. */
    @ExceptionHandler(FxUnavailable::class, CallNotPermittedException::class)
    fun fx(e: Exception): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.message ?: "").apply { title = "fx-unavailable" }

    /** Una cabecera obligatoria que falta llega como `ServletRequestBindingException` (su subclase para cabeceras). */
    override fun handleServletRequestBindingException(
        ex: ServletRequestBindingException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any>? =
        if (ex is MissingRequestHeaderException && ex.headerName == IDEMPOTENCY_HEADER) {
            ResponseEntity.badRequest().body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "falta la cabecera $IDEMPOTENCY_HEADER").apply { title = "idempotency-key-required" })
        } else super.handleServletRequestBindingException(ex, headers, status, request)

    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any>? = ResponseEntity.badRequest().body(
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "la transferencia tiene ${ex.errorCount} errores").apply {
            title = "invalid-transfer"
            setProperty("errors", ex.bindingResult.fieldErrors.map { mapOf("field" to it.field, "message" to it.defaultMessage) }.sortedBy { it["field"] })
        },
    )
}
