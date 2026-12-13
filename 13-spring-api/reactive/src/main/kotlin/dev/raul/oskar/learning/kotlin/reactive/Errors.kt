package dev.raul.oskar.learning.kotlin.reactive

import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.bind.support.WebExchangeBindException
import org.springframework.web.reactive.result.method.annotation.ResponseEntityExceptionHandler
import org.springframework.web.server.MissingRequestValueException
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono
import java.math.BigDecimal

sealed class BankException(message: String, val status: HttpStatus, val title: String) : RuntimeException(message) {
    class AccountNotFound(account: String) : BankException("la cuenta $account no existe", HttpStatus.NOT_FOUND, "account-not-found")
    class InsufficientFunds(account: String, val available: BigDecimal) :
        BankException("la cuenta $account no tiene fondos suficientes", HttpStatus.UNPROCESSABLE_CONTENT, "insufficient-funds")
    class LimitExceeded(val limit: BigDecimal) : BankException("el monto supera $limit", HttpStatus.UNPROCESSABLE_CONTENT, "limit-exceeded")
    class CurrencyMismatch : BankException("las cuentas y la transferencia no tienen la misma moneda", HttpStatus.UNPROCESSABLE_CONTENT, "currency-mismatch")
    class KeyReused(key: String) : BankException("la clave $key ya se usó con otro cuerpo", HttpStatus.UNPROCESSABLE_CONTENT, "idempotency-key-reused")
}

class FxUnavailable(message: String) : RuntimeException(message)

/** El `ResponseEntityExceptionHandler` **reactivo** (otro paquete, otras firmas que el de MVC: devuelven `Mono`). */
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

    @ExceptionHandler(FxUnavailable::class, CallNotPermittedException::class)
    fun fx(e: Exception): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.message ?: "").apply { title = "fx-unavailable" }

    /**
     * En WebFlux, una cabecera obligatoria que falta llega como `MissingRequestValueException`, que el handler reactivo de
     * Spring 7 trata en su propio método (no en `handleServerWebInputException`, su clase madre: medido).
     */
    override fun handleMissingRequestValueException(
        ex: MissingRequestValueException, headers: HttpHeaders, status: HttpStatusCode, exchange: ServerWebExchange,
    ): Mono<ResponseEntity<Any>> =
        if (ex.name == IDEMPOTENCY_HEADER) {
            Mono.just(ResponseEntity.badRequest().body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "falta la cabecera $IDEMPOTENCY_HEADER").apply { title = "idempotency-key-required" }))
        } else super.handleMissingRequestValueException(ex, headers, status, exchange)

    override fun handleWebExchangeBindException(
        ex: WebExchangeBindException, headers: HttpHeaders, status: HttpStatusCode, exchange: ServerWebExchange,
    ): Mono<ResponseEntity<Any>> = Mono.just(
        ResponseEntity.badRequest().body(
            ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "la transferencia tiene ${ex.errorCount} errores").apply {
                title = "invalid-transfer"
                setProperty("errors", ex.bindingResult.fieldErrors.map { mapOf("field" to it.field, "message" to it.defaultMessage) }.sortedBy { it["field"] })
            },
        ),
    )
}
