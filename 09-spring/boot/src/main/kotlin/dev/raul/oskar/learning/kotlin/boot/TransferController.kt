package dev.raul.oskar.learning.kotlin.boot

import jakarta.validation.Valid
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal

const val ACCOUNT_PATTERN = """ACC-\d{8}-\d{2}"""

/**
 * El cuerpo de `POST /transfers`. Las anotaciones de Bean Validation llevan `@field:` para que queden en el **campo**,
 * donde Hibernate Validator las busca (ver la prueba `without a use-site target …` para lo que pasa sin él).
 *
 * Los tipos son nullable a propósito: si el JSON no trae `amount`, con `BigDecimal` no nulo Jackson fallaría antes de
 * validar (un 400 genérico, sin decir qué campo falta). Nullable + `@field:NotNull` da un error por campo.
 */
data class TransferRequest(
    @field:NotBlank @field:Pattern(regexp = ACCOUNT_PATTERN) val from: String?,
    @field:NotBlank @field:Pattern(regexp = ACCOUNT_PATTERN) val to: String?,
    @field:NotNull @field:DecimalMin("0.01") @field:Digits(integer = 12, fraction = 2) val amount: BigDecimal?,
    @field:NotBlank val currency: String?,
) {
    fun toCommand() = TransferCommand(from!!, to!!, amount!!, currency!!)   // después de @Valid, ninguno es null
}

data class TransferResponse(val entryId: Long, val from: String, val to: String, val amount: BigDecimal, val currency: String)

/** La API REST: un controlador fino que valida la forma y delega las reglas en [TransferService]. */
@RestController
class TransferController(private val service: TransferService, private val properties: BankProperties) {

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    fun transfer(@Valid @RequestBody request: TransferRequest): TransferResponse {
        if (request.currency !in properties.currencies) throw UnsupportedCurrency(request.currency!!)
        val entry = service.transfer(request.toCommand())
        return TransferResponse(entry.id, entry.from, entry.to, entry.amount, entry.currency)
    }

    @GetMapping("/accounts/{id}")
    fun account(@PathVariable id: String): Account = service.account(id)
}

/** Un error de la petición (no del dominio): moneda que el Banco no opera. 400, no 422. */
class UnsupportedCurrency(val currency: String) : RuntimeException("moneda no soportada: $currency")
