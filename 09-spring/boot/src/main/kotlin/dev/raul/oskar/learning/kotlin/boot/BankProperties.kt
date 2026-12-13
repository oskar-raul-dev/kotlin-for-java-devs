package dev.raul.oskar.learning.kotlin.boot

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotEmpty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated
import java.math.BigDecimal

/**
 * Los límites del Banco, enlazados desde `application.yml` (`bank.*`) **por constructor**: una `data class` inmutable,
 * sin setters ni `lateinit`. En Boot 3+ no hace falta `@ConstructorBinding` cuando hay un solo constructor (en Boot
 * 2.7, sí: lección `21 · boot27`). `@Validated` hace que una propiedad inválida tire el arranque, no el primer uso.
 */
@Validated
@ConfigurationProperties("bank")
data class BankProperties(
    @field:DecimalMin("0.01") val maxTransfer: BigDecimal,
    @field:NotEmpty val currencies: Set<String>,
    val accounts: List<SeedAccount> = emptyList(),
) {
    data class SeedAccount(val id: String, val currency: String, val balance: BigDecimal)
}
