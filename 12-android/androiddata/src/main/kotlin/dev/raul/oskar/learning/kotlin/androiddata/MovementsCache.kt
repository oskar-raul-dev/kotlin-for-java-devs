package dev.raul.oskar.learning.kotlin.androiddata

import dev.raul.oskar.learning.kotlin.cases.Account
import dev.raul.oskar.learning.kotlin.cases.BankApi
import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Movement
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * La base local como **fuente de verdad** (el camino de lectura de una app *offline-first*): la pantalla observa Room,
 * nunca la red; `refresh` trae del servidor y escribe en Room, y Room avisa a quien observa. Sin red, la pantalla sigue
 * mostrando lo último guardado. (El camino de escritura sin red, con la cola de transferencias pendientes, es el ⚡.)
 */
class MovementsCache(private val dao: LedgerDao, private val api: BankApi) {

    fun account(id: String): Flow<Account?> = dao.account(id).map { it?.toAccount() }

    /** `distinctUntilChanged`: Room vuelve a emitir ante cualquier cambio de la tabla, aunque sea de otra cuenta. */
    fun movements(accountId: String): Flow<List<Movement>> =
        dao.movements(accountId).map { rows -> rows.map { it.toMovement() } }.distinctUntilChanged()

    /** Lo mismo sin `distinctUntilChanged`, para ver cuántas veces emite de más. */
    fun movementsRaw(accountId: String): Flow<List<Movement>> = dao.movements(accountId).map { rows -> rows.map { it.toMovement() } }

    /** Devuelve `false` si no hay red: la pantalla sigue con lo guardado y puede avisar. */
    suspend fun refresh(accountId: String): Boolean = try {
        val account = api.account(accountId)
        val movements = api.movements(accountId)
        dao.upsertAccount(AccountEntity(account.id, account.owner, account.balance.cents()))
        dao.upsertMovements(movements.map { MovementEntity(it.entryId, accountId, it.description, it.direction.toString(), it.amount.cents()) })
        true
    } catch (e: IOException) {
        false
    }

    private fun Money.cents() = amount.movePointRight(2).longValueExact()
    private fun AccountEntity.toAccount() = Account(id, owner, Money.ofCents(balanceCents))
    private fun MovementEntity.toMovement() = Movement(entryId, description, direction.single(), Money.ofCents(amountCents))
}
