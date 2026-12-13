package dev.raul.oskar.learning.kotlin.reactive

import jakarta.validation.Valid
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated
import java.math.BigDecimal
import java.time.Duration

/** La misma configuración que `mvc` (sin el modo HTTP del proveedor, que aquí solo es falso). */
@Validated
@ConfigurationProperties("bank")
data class BankProperties(
    @field:DecimalMin("0.01") val maxTransfer: BigDecimal,
    @field:NotEmpty val currencies: Set<String>,
    @field:Valid val security: Security,
    val fx: Fx,
) {
    data class Security(@field:Size(min = 32) val jwtSecret: String, val tokenMinutes: Long, @field:NotEmpty val users: List<User>)
    data class User(val username: String, val password: String, val scope: String)
    data class Fx(val fakeFailures: Int, val cacheTtl: Duration)
}
