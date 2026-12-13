package dev.raul.oskar.learning.kotlin.shared

import dev.raul.oskar.learning.kotlin.kmp.Cents
import dev.raul.oskar.learning.kotlin.kmp.PortfolioRow
import dev.raul.oskar.learning.kotlin.kmp.Position
import dev.raul.oskar.learning.kotlin.kmp.portfolioRows
import io.ktor.client.plugins.ResponseException
import kotlinx.io.IOException

/**
 * El repositorio que ocultan las apps: pide a la red, guarda en la base y, si la red falla, responde con la caché. La
 * lógica está en commonMain y no sabe de plataformas; las dependencias se pasan en el constructor (sin reflexión,
 * que Kotlin/Native no tiene).
 */
class PortfolioRepository(private val api: BankApi, private val store: LocalStore) {

    /** El saldo: de la red si se puede (y se guarda), de la caché si no. `fromCache` dice de dónde salió. */
    suspend fun balance(accountId: String): Pair<CachedAccount?, Boolean> = try {
        val dto = api.account(accountId)
        val account = CachedAccount(dto.id, dto.currency, Cents.parse(dto.balance))
        store.cache(account)
        store.saveMovements(accountId, api.movements(accountId).map { CachedMovement(it.entryId, it.description, it.direction.single(), Cents.parse(it.amount)) })
        account to false
    } catch (e: IOException) {
        store.account(accountId) to true
    } catch (e: ResponseException) {
        store.account(accountId) to true
    }

    /** El tablero del portafolio con los últimos precios. */
    suspend fun portfolio(): List<PortfolioRow> {
        val positions = api.positions().map { Position(it.symbol, it.quantity, Cents.parse(it.averageCost)) }
        val prices = api.prices().associate { it.symbol to Cents.parse(it.price) }
        return portfolioRows(positions, prices)
    }
}
