package dev.raul.oskar.learning.kotlin.mockk

import dev.raul.oskar.learning.kotlin.cases.Account
import dev.raul.oskar.learning.kotlin.cases.AccountRepository
import dev.raul.oskar.learning.kotlin.cases.FxRateClient
import java.math.BigDecimal
import java.util.Currency

/**
 * *Fakes*: implementaciones de verdad, simples y en memoria. Frente a un mock, una prueba con fakes comprueba el
 * **estado** final (qué quedó guardado) y no el guion de llamadas, así que no se rompe al cambiar cómo el servicio
 * usa su dependencia. Son la opción cuando el puerto es nuestro y chico.
 */
class InMemoryAccountRepository(vararg initial: Account) : AccountRepository {
    private val rows = initial.associateBy { it.id }.toMutableMap()
    val saves = mutableListOf<Account>()

    override fun find(id: String): Account? = rows[id]

    override fun save(account: Account) {
        rows[account.id] = account
        saves += account
    }
}

/** Tasas fijas; una moneda sin tasa lanza, como un cliente remoto que responde 404. */
class FixedFxRateClient(private val rates: Map<Pair<Currency, Currency>, BigDecimal>) : FxRateClient {
    var calls = 0
        private set

    override suspend fun rate(from: Currency, to: Currency): BigDecimal {
        calls++
        return rates[from to to] ?: throw IllegalStateException("sin tasa $from→$to")
    }
}

/**
 * Por qué `any()` de Mockito da `NullPointerException` en Kotlin: devuelve `null` con un tipo de plataforma (`T!`) y
 * Kotlin, al pasar un valor de plataforma a un parámetro no nullable, inserta un chequeo de null **antes** de llamar.
 * Cualquier método Java que devuelva null muestra lo mismo: `currencyOf(System.getProperty("no.existe"))`.
 */
fun currencyOf(code: String): Currency = Currency.getInstance(code)
