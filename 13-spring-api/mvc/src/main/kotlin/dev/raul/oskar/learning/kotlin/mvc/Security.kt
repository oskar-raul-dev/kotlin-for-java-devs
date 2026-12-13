package dev.raul.oskar.learning.kotlin.mvc

import com.nimbusds.jose.jwk.source.ImmutableSecret
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.security.MessageDigest
import java.time.Clock
import java.time.Duration
import javax.crypto.spec.SecretKeySpec

/**
 * Seguridad con el DSL de Kotlin (`http { … }`): la API es un *resource server* que valida JWT firmados con HMAC, y
 * ella misma los emite en `POST /auth/token` (no hay servidor de autorización aparte). Sin sesión (cada petición trae
 * su token), sin CSRF (no hay cookies). Lo público: el token, `health` y la documentación; el resto de Actuator pide
 * el *scope* `ops`.
 */
@Configuration
class SecurityConfig(private val properties: BankProperties) {

    private val key get() = SecretKeySpec(properties.security.jwtSecret.toByteArray(), "HmacSHA256")

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            csrf { disable() }
            sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
            authorizeHttpRequests {
                authorize("/auth/token", permitAll)
                authorize("/actuator/health/**", permitAll)
                authorize("/v3/api-docs/**", permitAll)
                authorize("/swagger-ui/**", permitAll)
                authorize("/actuator/**", hasAuthority("SCOPE_ops"))
                authorize(anyRequest, authenticated)
            }
            oauth2ResourceServer { jwt { } }
        }
        return http.build()
    }

    @Bean
    fun jwtDecoder(): JwtDecoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build()

    @Bean
    fun jwtEncoder(): JwtEncoder = NimbusJwtEncoder(ImmutableSecret(key))
}

data class TokenRequest(val username: String, val password: String)
data class TokenResponse(val token: String)

/** Emite un JWT si el usuario existe en la configuración (comparación en tiempo constante). */
@RestController
class TokenController(private val properties: BankProperties, private val encoder: JwtEncoder, private val clock: Clock) {

    @PostMapping("/auth/token")
    fun token(@RequestBody request: TokenRequest): TokenResponse {
        val user = properties.security.users.firstOrNull {
            it.username == request.username && MessageDigest.isEqual(it.password.toByteArray(), request.password.toByteArray())
        } ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "credenciales inválidas")
        val now = clock.instant()
        val claims = JwtClaimsSet.builder()
            .issuer("bank-api").subject(user.username).issuedAt(now)
            .expiresAt(now.plus(Duration.ofMinutes(properties.security.tokenMinutes)))
            .claim("scope", user.scope)
            .build()
        val header = JwsHeader.with(MacAlgorithm.HS256).build()
        return TokenResponse(encoder.encode(JwtEncoderParameters.from(header, claims)).tokenValue)
    }
}
