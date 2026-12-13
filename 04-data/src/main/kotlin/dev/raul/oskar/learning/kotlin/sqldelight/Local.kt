package dev.raul.oskar.learning.kotlin.sqldelight

import app.cash.sqldelight.ColumnAdapter
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.MovementRow
import dev.raul.oskar.learning.kotlin.sqldelight.db.Account
import dev.raul.oskar.learning.kotlin.sqldelight.db.LocalDb
import dev.raul.oskar.learning.kotlin.sqldelight.db.Movement
import dev.raul.oskar.learning.kotlin.sqldelight.db.Watchlist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.util.Properties

// La capa local de la app (la que usará 11-multiplatform): el SQL vive en los .sq de src/main/sqldelight, y SQLDelight
// genera LocalDb, AccountQueries, MovementQueries, WatchlistQueries y una data class por tabla y por proyección.
// Aquí solo se conecta, se adaptan tipos y se traduce entre centavos (SQLite) y BigDecimal (el resto del curso).

/** `TEXT AS BigDecimal` (Watchlist.sq): cómo se guarda y se lee. Sin adaptador, LocalDb no se puede construir. */
val bigDecimalAdapter = object : ColumnAdapter<BigDecimal, String> {
    override fun decode(databaseValue: String) = BigDecimal(databaseValue)
    override fun encode(value: BigDecimal) = value.toPlainString()
}

/**
 * SQLite en memoria con las foreign keys encendidas (SQLite las trae apagadas, como en jdbc). Pasar `schema` hace que
 * el driver cree la base si está vacía o la migre según `PRAGMA user_version`.
 */
fun inMemoryDriver(): SqlDriver =
    JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, Properties().apply { put("foreign_keys", "true") }, LocalDb.Schema)

/** Un archivo SQLite: el mismo driver, con `jdbc:sqlite:<ruta>`. Si la base es de una versión vieja, se migra. */
fun fileDriver(path: String): SqlDriver =
    JdbcSqliteDriver("jdbc:sqlite:$path", Properties().apply { put("foreign_keys", "true") }, LocalDb.Schema)

fun localDb(driver: SqlDriver) = LocalDb(driver, Watchlist.Adapter(alert_priceAdapter = bigDecimalAdapter))

/** Centavos ↔ BigDecimal de escala 2: SQLite no tiene decimal exacto (en jdbc los montos eran TEXT). */
fun BigDecimal.toCents(): Long = movePointRight(2).longValueExact()
fun Long.fromCents(): BigDecimal = BigDecimal.valueOf(this, 2)

/** Saldos y movimientos del Banco guardados en el teléfono. */
class LocalLedger(private val db: LocalDb) {

    fun cache(account: AccountRow) =
        db.accountQueries.upsert(id = account.id, currency = account.currency, balanceCents = account.balance.toCents())

    fun account(id: String): AccountRow? = db.accountQueries.selectById(id).executeAsOneOrNull()?.toRow()

    fun accounts(): List<AccountRow> = db.accountQueries.selectAll().executeAsList().map { it.toRow() }

    /** La proyección generada (`TotalByCurrency`) trae `total_cents` como `Long?`: SUM puede ser NULL. */
    fun totals(): Map<String, BigDecimal> =
        db.accountQueries.totalByCurrency().executeAsList().associate { it.currency to (it.total_cents ?: 0L).fromCents() }

    /**
     * Guarda los movimientos que llegaron del servidor, todos o ninguno (`transaction`). `INSERT OR IGNORE` hace que
     * repetir una sincronización no duplique filas. Ojo: en SQLite, OR IGNORE también descarta en silencio una fila que
     * viola un CHECK (prueba `INSERT OR IGNORE also swallows CHECK violations`); una foreign key rota sí lanza.
     */
    fun saveMovements(accountId: String, movements: List<MovementRow>) = db.transaction {
        movements.forEach { m ->
            db.movementQueries.insert(
                Movement(m.entryId, accountId, m.description, m.direction.toString(), m.amount.toCents()),
            )
        }
    }

    fun movements(accountId: String): List<MovementRow> = db.movementQueries.byAccount(accountId).executeAsList().map { it.toRow() }

    /** Paginación por clave: la página que sigue a `afterEntryId`. */
    fun page(accountId: String, afterEntryId: Long, limit: Long): List<MovementRow> =
        db.movementQueries.byAccountAfter(accountId, afterEntryId, limit).executeAsList().map { it.toRow() }

    /** El saldo recalculado desde los movimientos guardados. */
    fun netFromMovements(accountId: String): BigDecimal = db.movementQueries.netCents(accountId).executeAsOne().fromCents()

    fun movementCount(): Long = db.movementQueries.countAll().executeAsOne()

    /** Los saldos como `Flow`: vuelve a consultar cada vez que **cualquier** fila de `account` cambia. */
    fun accountsFlow(): Flow<List<Account>> = db.accountQueries.selectAll().asFlow().mapToList(Dispatchers.IO)

    private fun Account.toRow() = AccountRow(id, currency, balance_cents.fromCents())

    private fun Movement.toRow() =
        MovementRow(entry_id, description, direction.single(), amount_cents.fromCents())
}

/** La lista de seguimiento de tickers del Mercado. */
class LocalWatchlist(private val db: LocalDb) {
    fun add(symbol: String, alertPrice: BigDecimal? = null) = db.watchlistQueries.add(symbol, alertPrice)
    fun setAlert(symbol: String, alertPrice: BigDecimal?) = db.watchlistQueries.setAlert(alertPrice, symbol)
    fun remove(symbol: String) = db.watchlistQueries.remove(symbol)
    fun all(): List<Watchlist> = db.watchlistQueries.selectAll().executeAsList()
}
