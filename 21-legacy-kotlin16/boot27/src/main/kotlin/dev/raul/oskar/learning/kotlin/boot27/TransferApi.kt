package dev.raul.oskar.learning.kotlin.boot27

import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.math.BigDecimal
import java.net.URI
import javax.validation.Valid
import javax.validation.constraints.DecimalMin
import javax.validation.constraints.Digits
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Pattern

const val ACCOUNT_PATTERN = """ACC-\d{8}-\d{2}"""

/** Igual que en `09-spring/boot`, con `javax.validation`. En 1.6, `@field:` es obligatorio (lección `09 · boot`). */
data class TransferRequest(
    @field:NotBlank @field:Pattern(regexp = ACCOUNT_PATTERN) val from: String?,
    @field:NotBlank @field:Pattern(regexp = ACCOUNT_PATTERN) val to: String?,
    @field:NotNull @field:DecimalMin("0.01") @field:Digits(integer = 12, fraction = 2) val amount: BigDecimal?,
    @field:NotBlank val currency: String?,
)

data class TransferResponse(val entryId: Long, val from: String, val to: String, val amount: BigDecimal, val currency: String)

@Service
@Validated
class TransferService(private val ledger: JpaLedger, private val properties: BankProperties) {
    fun transfer(from: String, to: String, amount: BigDecimal): Entry {
        val scaled = JpaLedger.scaled(amount)
        if (from == to) throw BankException.SameAccount(from)
        if (scaled > properties.maxTransfer) throw BankException.LimitExceeded(properties.maxTransfer)
        return ledger.transfer(from, to, scaled)
    }

    fun account(id: String): Account = ledger.find(id) ?: throw BankException.AccountNotFound(id)
}

class UnsupportedCurrency(val currency: String) : RuntimeException("moneda no soportada: $currency")

@RestController
class TransferController(private val service: TransferService, private val properties: BankProperties) {

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    fun transfer(@Valid @RequestBody request: TransferRequest): TransferResponse {
        if (request.currency !in properties.currencies) throw UnsupportedCurrency(request.currency!!)
        val e = service.transfer(request.from!!, request.to!!, request.amount!!)
        return TransferResponse(e.id, e.from, e.to, e.amount, e.currency)
    }

    @GetMapping("/accounts/{id}")
    fun account(@PathVariable id: String): Account = service.account(id)
}

/**
 * Spring 5.3 no tiene `ProblemDetail` (llegó en Spring 6): el cuerpo RFC 7807 se escribía a mano (o con una librería
 * como problem-spring-web). Mismo JSON y mismo `application/problem+json` que `09-spring/boot`, para que el contrato
 * de pruebas sea el mismo. `@JsonAnyGetter` pone las propiedades extra al nivel de arriba, como `ProblemDetail`.
 */
data class Problem(val type: URI?, val title: String, val status: Int, val detail: String) {
    @get:com.fasterxml.jackson.annotation.JsonAnyGetter
    val extra: MutableMap<String, Any?> = linkedMapOf()
}

@RestControllerAdvice
class ProblemHandler {
    private fun respond(status: HttpStatus, problem: Problem): ResponseEntity<Problem> =
        ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem)

    @ExceptionHandler(BankException::class)
    fun bank(e: BankException): ResponseEntity<Problem> {
        val problem = Problem(URI.create("https://bank.example/problems/${e.type}"), e.type, e.status.value(), e.message ?: "")
        when (e) {
            is BankException.InsufficientFunds -> problem.extra["available"] = e.available
            is BankException.LimitExceeded -> problem.extra["limit"] = e.limit
            is BankException.AccountNotFound -> problem.extra["account"] = e.account
            is BankException.CurrencyMismatch, is BankException.SameAccount -> Unit
        }
        return respond(e.status, problem)
    }

    @ExceptionHandler(UnsupportedCurrency::class)
    fun currency(e: UnsupportedCurrency) =
        respond(HttpStatus.BAD_REQUEST, Problem(null, "unsupported-currency", 400, e.message ?: ""))

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun invalid(e: MethodArgumentNotValidException): ResponseEntity<Problem> {
        val problem = Problem(null, "invalid-transfer", 400, "la transferencia tiene ${e.errorCount} errores")
        problem.extra["errors"] = e.bindingResult.fieldErrors
            .map { mapOf("field" to it.field, "message" to it.defaultMessage) }
            .sortedBy { it["field"] }
        return respond(HttpStatus.BAD_REQUEST, problem)
    }
}
