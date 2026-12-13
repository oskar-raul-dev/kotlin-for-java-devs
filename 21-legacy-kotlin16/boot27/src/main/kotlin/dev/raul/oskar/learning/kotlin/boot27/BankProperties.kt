package dev.raul.oskar.learning.kotlin.boot27

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.ConstructorBinding
import org.springframework.validation.annotation.Validated
import java.math.BigDecimal
import javax.validation.constraints.DecimalMin
import javax.validation.constraints.NotEmpty

/**
 * Los límites del Banco. Diferencias con Boot 3+ (`09-spring/boot`):
 * - `@ConstructorBinding` es **obligatoria** para crear por constructor el bean de una clase inmutable: sin ella,
 *   Boot 2.x crea el bean como cualquier otro, inyectando los parámetros del constructor como beans, y no arranca
 *   ("No qualifying bean of type 'java.math.BigDecimal'", medido en la prueba `without ConstructorBinding …`). En
 *   Boot 3, con un solo constructor ya no hace falta.
 * - `javax.validation`, no `jakarta.validation`.
 */
@ConstructorBinding
@Validated
@ConfigurationProperties("bank")
data class BankProperties(
    @field:DecimalMin("0.01") val maxTransfer: BigDecimal,
    @field:NotEmpty val currencies: Set<String>,
    val accounts: List<SeedAccount> = emptyList(),
) {
    data class SeedAccount(val id: String, val currency: String, val balance: BigDecimal)
}
