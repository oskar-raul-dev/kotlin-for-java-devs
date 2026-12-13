package dev.raul.oskar.learning.kotlin.reactive

import jakarta.validation.Valid
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.reactive.function.server.bodyValueAndAwait
import org.springframework.web.reactive.function.server.coRouter
import java.math.BigDecimal

const val IDEMPOTENCY_HEADER = "Idempotency-Key"
const val ACCOUNT_PATTERN = """ACC-\d{8}-\d{2}"""

data class TransferRequest(
    @field:NotBlank @field:Pattern(regexp = ACCOUNT_PATTERN) val from: String?,
    @field:NotBlank @field:Pattern(regexp = ACCOUNT_PATTERN) val to: String?,
    @field:NotNull @field:DecimalMin("0.01") @field:Digits(integer = 12, fraction = 2) val amount: BigDecimal?,
    @field:NotBlank val currency: String?,
) {
    fun toCommand() = TransferCommand(from!!, to!!, amount!!, currency!!)
}

/** Las transferencias y las cuentas con controladores anotados `suspend`. */
@RestController
class BankController(private val transfers: TransferFacade, private val accounts: AccountQueries) {

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun transfer(@RequestHeader(IDEMPOTENCY_HEADER) key: String, @Valid @RequestBody request: TransferRequest): TransferDto =
        transfers.transfer(key, request.toCommand())

    @GetMapping("/accounts/{id}")
    suspend fun account(@PathVariable id: String): AccountDto = accounts.find(id)
}

/** Las tasas con una ruta funcional `coRouter`, para ver los dos estilos en la misma app. */
@Configuration
class FxRoutes {
    @Bean
    fun fxRouter(fx: FxService) = coRouter {
        GET("/fx/{from}/{to}") { request ->
            ok().bodyValueAndAwait(fx.rate(request.pathVariable("from").uppercase(), request.pathVariable("to").uppercase()))
        }
    }
}
