package dev.raul.oskar.learning.kotlin.shared

import app.cash.sqldelight.ColumnAdapter
import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOne
import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.db.SqlDriver
import dev.raul.oskar.learning.kotlin.kmp.Cents
import dev.raul.oskar.learning.kotlin.sqldelight.db.LocalDb
import dev.raul.oskar.learning.kotlin.sqldelight.db.Movement
import dev.raul.oskar.learning.kotlin.sqldelight.db.Watchlist
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

// La capa local de 04-data/sqldelight llevada a código común. Los .sq son los mismos (salvo el tipo de alert_price);
// el Kotlin cambia en dos cosas: los montos son Cents (no BigDecimal) y, con generateAsync, cada consulta se espera
// con `awaitAsList()` dentro de una función `suspend`.

/** `TEXT AS Cents`: se guarda como "150.25", igual que el BigDecimal de 04-data, así que una base de allá se lee aquí. */
val centsAdapter = object : ColumnAdapter<Cents, String> {
    override fun decode(databaseValue: String) = Cents.parse(databaseValue)
    override fun encode(value: Cents) = value.toString()
}

fun localDb(driver: SqlDriver) = LocalDb(driver, Watchlist.Adapter(alert_priceAdapter = centsAdapter))

/** Un saldo en caché. */
data class CachedAccount(val id: String, val currency: String, val balance: Cents)

/** Un movimiento: como `jdbc.MovementRow`, con Cents. */
data class CachedMovement(val entryId: Long, val description: String, val direction: Char, val amount: Cents)

/** Saldos, movimientos y lista de seguimiento guardados en el dispositivo. No sabe en qué plataforma corre. */
class LocalStore(private val db: LocalDb) {

    suspend fun cache(account: CachedAccount) {
        db.accountQueries.upsert(id = account.id, currency = account.currency, balanceCents = account.balance.value)
    }

    suspend fun account(id: String): CachedAccount? =
        db.accountQueries.selectById(id).awaitAsOneOrNull()?.let { CachedAccount(it.id, it.currency, Cents(it.balance_cents)) }

    suspend fun accounts(): List<CachedAccount> =
        db.accountQueries.selectAll().awaitAsList().map { CachedAccount(it.id, it.currency, Cents(it.balance_cents)) }

    /** Todos o ninguno; `INSERT OR IGNORE` hace que repetir una sincronización no duplique filas. */
    suspend fun saveMovements(accountId: String, movements: List<CachedMovement>) {
        db.transaction {
            movements.forEach { m ->
                db.movementQueries.insert(Movement(m.entryId, accountId, m.description, m.direction.toString(), m.amount.value))
            }
        }
    }

    suspend fun movements(accountId: String): List<CachedMovement> =
        db.movementQueries.byAccount(accountId).awaitAsList().map { CachedMovement(it.entry_id, it.description, it.direction.single(), Cents(it.amount_cents)) }

    suspend fun movementCount(): Long = db.movementQueries.countAll().awaitAsOne()

    suspend fun watch(symbol: String, alert: Cents? = null) {
        db.watchlistQueries.add(symbol, alert)
    }

    suspend fun watchlist(): List<Pair<String, Cents?>> = db.watchlistQueries.selectAll().awaitAsList().map { it.symbol to it.alert_price }

    /**
     * Los saldos como `Flow`. SQLDelight vuelve a consultar con cualquier cambio de la tabla `account`, aunque sea de
     * otra fila; `distinctUntilChanged` corta las emisiones repetidas.
     */
    fun accountsFlow(dispatcher: CoroutineDispatcher): Flow<List<CachedAccount>> =
        db.accountQueries.selectAll().asFlow().mapToList(dispatcher)
            .map { rows -> rows.map { CachedAccount(it.id, it.currency, Cents(it.balance_cents)) } }
            .distinctUntilChanged()

    /** Lo mismo sin `distinctUntilChanged`, para medir la diferencia. */
    fun accountsFlowRaw(dispatcher: CoroutineDispatcher): Flow<List<CachedAccount>> =
        db.accountQueries.selectAll().asFlow().mapToList(dispatcher)
            .map { rows -> rows.map { CachedAccount(it.id, it.currency, Cents(it.balance_cents)) } }
}
