package dev.raul.oskar.learning.kotlin.mvc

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
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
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

@RestController
class BankController(private val transfers: TransferFacade, private val accounts: AccountQueries, private val fx: FxService) {

    /** La cabecera es obligatoria: sin ella, `MissingRequestHeaderException` → 400 `idempotency-key-required`. */
    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    fun transfer(@RequestHeader(IDEMPOTENCY_HEADER) key: String, @Valid @RequestBody request: TransferRequest): TransferDto =
        transfers.transfer(key, request.toCommand())

    @GetMapping("/accounts/{id}")
    fun account(@PathVariable id: String): AccountDto = accounts.find(id)

    @GetMapping("/fx/{from}/{to}")
    fun rate(@PathVariable from: String, @PathVariable to: String): FxDto = fx.rate(from.uppercase(), to.uppercase())
}
