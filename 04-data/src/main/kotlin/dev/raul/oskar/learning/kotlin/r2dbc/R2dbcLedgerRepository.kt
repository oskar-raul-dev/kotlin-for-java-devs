package dev.raul.oskar.learning.kotlin.r2dbc

import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.MovementRow
import io.r2dbc.spi.Connection
import io.r2dbc.spi.ConnectionFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.awaitFirst
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactive.awaitSingle
import reactor.core.publisher.Flux
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

/**
 * El ledger del Banco de `jdbc`, con R2DBC y corrutinas: las mismas operaciones (y las mismas filas, `AccountRow` y
 * `MovementRow`), con `suspend` en vez de bloquear y `Flow` en vez de `List` para lo que puede ser largo.
 *
 * Lo que R2DBC **no** trae y JPA sí: ni carga perezosa, ni cascadas, ni contexto de persistencia. Es SQL con otra
 * forma de esperar.
 */
class R2dbcLedgerRepository(private val db: ConnectionFactory, private val dialect: R2dbcDialect) {
    private fun p(i: Int) = dialect.p(i)

    suspend fun recreateSchema() = db.useConnection { c ->
        (dialect.dropTables + dialect.createTables).forEach { c.createStatement(it).execute().awaitFirst().rowsUpdated.awaitFirstOrNull() }
    }

    /** Lote en una transacción: varias ligaduras en **una** sentencia (`add()`), un viaje por fila en el driver. */
    suspend fun openAccounts(accounts: List<AccountRow>): Long = db.inTransaction {
        val st = createStatement("INSERT INTO account (id, currency, balance, status) VALUES (${p(1)}, ${p(2)}, ${p(3)}, ${p(4)})")
        accounts.forEachIndexed { i, a ->
            if (i > 0) st.add()
            st.bindAll(a.id, a.currency, a.balance, a.status)
        }
        Flux.from(st.execute()).flatMap { it.rowsUpdated }.reduce(0L, Long::plus).awaitSingle()
    }

    suspend fun findAccount(id: String): AccountRow? =
        db.useConnection { c -> c.queryList("SELECT id, currency, balance, status FROM account WHERE id = ${p(1)}", id, map = ::toAccount) }
            .firstOrNull()

    /** Todas las cuentas como `Flow`: fría, con su propia conexión, que se libera también si el colector cancela. */
    fun accounts(): Flow<AccountRow> = db.queryFlow("SELECT id, currency, balance, status FROM account ORDER BY id", map = ::toAccount)

    suspend fun totalBalance(currency: String): BigDecimal = db.useConnection { c ->
        c.queryList("SELECT COALESCE(SUM(balance), 0) AS total FROM account WHERE currency = ${p(1)}", currency) { amount(it.value("total")) }.single()
    }

    /**
     * La transferencia como un asiento de doble partida, todo o nada, en **una** conexión con su transacción. Si el
     * origen queda negativo, el `CHECK` falla y se revierte todo. Devuelve el id generado del asiento
     * (`returnGeneratedValues`: el driver agrega `RETURNING` en PostgreSQL o usa el id de MySQL).
     */
    suspend fun transfer(key: String, from: String, to: String, amount: BigDecimal, description: String, bookedOn: LocalDate): Long =
        db.inTransaction {
            val entryId = createStatement("INSERT INTO journal_entry (idempotency_key, description, booked_on) VALUES (${p(1)}, ${p(2)}, ${p(3)})")
                .bindAll(key, description, bookedOn)
                .returnGeneratedValues("id")
                .execute().awaitFirst()
                .map { row, _ -> row.value<Number>("id").toLong() }
                .awaitFirst()
            for ((account, direction) in listOf(from to "C", to to "D")) {
                update("INSERT INTO posting (entry_id, account_id, direction, amount) VALUES (${p(1)}, ${p(2)}, ${p(3)}, ${p(4)})",
                    entryId, account, direction, amount)
            }
            move(this, from, amount.negate())
            move(this, to, amount)
            entryId
        }

    private suspend fun move(c: Connection, account: String, delta: BigDecimal) {
        val changed = c.update("UPDATE account SET balance = balance + ${p(1)} WHERE id = ${p(2)} AND status = 'OPEN'", delta, account)
        check(changed == 1L) { "cuenta inexistente o no abierta: $account" }
    }

    /** Los movimientos de una cuenta como `Flow` (el caso del temario: una consulta larga que no se junta en memoria). */
    fun movements(accountId: String): Flow<MovementRow> = db.queryFlow(
        """
        SELECT e.id AS entry_id, e.description, p.direction, p.amount
        FROM posting p JOIN journal_entry e ON e.id = p.entry_id
        WHERE p.account_id = ${p(1)} ORDER BY e.id
        """.trimIndent(),
        accountId,
    ) { MovementRow(it.value<Number>("entry_id").toLong(), it.value("description"), it.value<String>("direction").single(), amount(it.value("amount"))) }

    suspend fun unbalancedEntries(): List<Long> = db.queryFlow(
        """
        SELECT entry_id FROM posting GROUP BY entry_id
        HAVING SUM(CASE WHEN direction = 'D' THEN amount ELSE 0 END)
            <> SUM(CASE WHEN direction = 'C' THEN amount ELSE 0 END)
        """.trimIndent(),
    ) { it.value<Number>("entry_id").toLong() }.toList()

    private fun amount(value: BigDecimal): BigDecimal = value.setScale(2, RoundingMode.HALF_EVEN)

    private fun toAccount(row: io.r2dbc.spi.Row) = AccountRow(
        id = row.value("id"),
        currency = row.value<String>("currency").trim(),
        balance = amount(row.value("balance")),
        status = row.value("status"),
    )
}
