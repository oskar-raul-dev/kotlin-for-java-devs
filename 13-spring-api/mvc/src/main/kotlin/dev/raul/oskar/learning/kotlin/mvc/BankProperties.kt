package dev.raul.oskar.learning.kotlin.mvc

import jakarta.validation.Valid
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated
import java.math.BigDecimal
import java.time.Duration

/** Toda la configuración propia de la API, tipada, inmutable y validada al arrancar. */
@Validated
@ConfigurationProperties("bank")
data class BankProperties(
    @field:DecimalMin("0.01") val maxTransfer: BigDecimal,
    @field:NotEmpty val currencies: Set<String>,
    @field:Valid val security: Security,
    @field:Valid val fx: Fx,
) {
    data class Security(
        @field:Size(min = 32) val jwtSecret: String,
        val tokenMinutes: Long,
        @field:NotEmpty val users: List<User>,
    )

    data class User(val username: String, val password: String, val scope: String)

    data class Fx(val mode: String, val baseUrl: String, val fakeFailures: Int, val cacheTtl: Duration)
}
