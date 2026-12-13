package dev.raul.oskar.learning.kotlin.reactive

import com.nimbusds.jose.jwk.source.ImmutableSecret
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.config.web.server.invoke
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder
import org.springframework.security.web.server.SecurityWebFilterChain
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.security.MessageDigest
import java.time.Clock
import java.time.Duration
import javax.crypto.spec.SecretKeySpec

/** La misma seguridad que `mvc`, con la cadena reactiva (`SecurityWebFilterChain`) y su DSL de Kotlin. */
@Configuration
@EnableWebFluxSecurity
class SecurityConfig(private val properties: BankProperties) {

    private val key get() = SecretKeySpec(properties.security.jwtSecret.toByteArray(), "HmacSHA256")

    @Bean
    fun filterChain(http: ServerHttpSecurity): SecurityWebFilterChain = http {
        csrf { disable() }
        authorizeExchange {
            authorize("/auth/token", permitAll)
            authorize("/actuator/health/**", permitAll)
            authorize("/v3/api-docs/**", permitAll)
            authorize("/swagger-ui/**", permitAll)
            authorize("/actuator/**", hasAuthority("SCOPE_ops"))
            authorize(anyExchange, authenticated)
        }
        oauth2ResourceServer { jwt { } }
    }

    @Bean
    fun jwtDecoder(): ReactiveJwtDecoder = NimbusReactiveJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build()

    @Bean
    fun jwtEncoder(): JwtEncoder = NimbusJwtEncoder(ImmutableSecret(key))
}

data class TokenRequest(val username: String, val password: String)
data class TokenResponse(val token: String)

@RestController
class TokenController(private val properties: BankProperties, private val encoder: JwtEncoder, private val clock: Clock) {
    @PostMapping("/auth/token")
    suspend fun token(@RequestBody request: TokenRequest): TokenResponse {
        val user = properties.security.users.firstOrNull {
            it.username == request.username && MessageDigest.isEqual(it.password.toByteArray(), request.password.toByteArray())
        } ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "credenciales inválidas")
        val now = clock.instant()
        val claims = JwtClaimsSet.builder().issuer("bank-api").subject(user.username).issuedAt(now)
            .expiresAt(now.plus(Duration.ofMinutes(properties.security.tokenMinutes))).claim("scope", user.scope).build()
        return TokenResponse(encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).tokenValue)
    }
}
