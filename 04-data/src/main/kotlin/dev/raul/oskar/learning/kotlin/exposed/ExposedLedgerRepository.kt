package dev.raul.oskar.learning.kotlin.exposed

import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.MovementRow
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.core.plus
import org.jetbrains.exposed.v1.core.sum
import org.jetbrains.exposed.v1.core.Case
import org.jetbrains.exposed.v1.core.decimalLiteral
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import org.jetbrains.exposed.v1.jdbc.upsert
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

/**
 * El ledger del Banco de `jdbc` con el **DSL** de Exposed: las mismas operaciones y las mismas filas (`AccountRow`,
 * `MovementRow`), sin una sola cadena de SQL. Cada método abre su `transaction(db) { }`: fuera de ese bloque no hay
 * conexión (prueba `a query used outside its transaction fails`).
 */
class ExposedLedgerRepository(private val db: Database) {

    /** El DDL lo genera SchemaUtils para el motor de `db`: identidad, decimales, CHECK y foreign keys. */
    fun recreateSchema() = transaction(db) {
        SchemaUtils.drop(*ledgerTables.reversedArray())
        SchemaUtils.create(*ledgerTables)
    }

    /** Lote: `batchInsert` manda un INSERT con muchas filas (o un lote JDBC) dentro de la transacción. */
    fun openAccounts(accounts: List<AccountRow>): Int = transaction(db) {
        Accounts.batchInsert(accounts) { a ->
            this[Accounts.id] = a.id
            this[Accounts.currency] = a.currency
            this[Accounts.balance] = a.balance
            this[Accounts.status] = a.status
        }.size
    }

    fun findAccount(id: String): AccountRow? = transaction(db) {
        Accounts.selectAll().where { Accounts.id eq id }.singleOrNull()?.toAccount()
    }

    fun accounts(): List<AccountRow> = transaction(db) {
        Accounts.selectAll().orderBy(Accounts.id).map { it.toAccount() }
    }

    /** `sum()` de cero filas es NULL también aquí: el tipo de la expresión es `BigDecimal?` y lo dice el compilador. */
    fun totalBalance(currency: String): BigDecimal = transaction(db) {
        val total = Accounts.balance.sum()
        Accounts.select(total).where { Accounts.currency eq currency }.single()[total] ?: BigDecimal.ZERO.setScale(2)
    }

    /**
     * La transferencia como un asiento de doble partida, todo o nada: si algo lanza dentro del bloque, Exposed hace
     * rollback. La actualización es **relativa** (`balance = balance - ?`), como en jdbc, para no perder escrituras.
     */
    fun transfer(key: String, from: String, to: String, amount: BigDecimal, description: String, bookedOn: LocalDate): Long =
        transaction(db) {
            val entryId = JournalEntries.insertAndGetId {
                it[idempotencyKey] = key
                it[JournalEntries.description] = description
                it[JournalEntries.bookedOn] = bookedOn
            }
            Postings.batchInsert(listOf(from to 'C', to to 'D')) { (account, direction) ->
                this[Postings.entry] = entryId
                this[Postings.account] = account
                this[Postings.direction] = direction
                this[Postings.amount] = amount
            }
            move(from, amount.negate())
            move(to, amount)
            entryId.value
        }

    private fun move(account: String, delta: BigDecimal) {
        val changed = Accounts.update({ (Accounts.id eq account) and (Accounts.status eq "OPEN") }) {
            it[balance] = balance + delta
        }
        check(changed == 1) { "cuenta inexistente o no abierta: $account" }
    }

    /** JOIN por la foreign key declarada: `innerJoin` sabe por qué columnas unir. */
    fun movements(accountId: String): List<MovementRow> = transaction(db) {
        (Postings innerJoin JournalEntries)
            .select(JournalEntries.id, JournalEntries.description, Postings.direction, Postings.amount)
            .where { Postings.account eq accountId }
            .orderBy(JournalEntries.id)
            .map { MovementRow(it[JournalEntries.id].value, it[JournalEntries.description], it[Postings.direction], amount(it[Postings.amount])) }
    }

    /** `LIKE` con el `%` en el valor; `lowerCase()` es la función SQL, no la de Kotlin. */
    fun entriesMatching(fragment: String): List<String> = transaction(db) {
        JournalEntries.select(JournalEntries.description)
            .where { JournalEntries.description.lowerCase() like "%${fragment.lowercase()}%" }
            .orderBy(JournalEntries.id to SortOrder.ASC)
            .map { it[JournalEntries.description] }
    }

    /** El invariante de la doble partida con `CASE` y `HAVING`, en el DSL. */
    fun unbalancedEntries(): List<Long> = transaction(db) {
        val zero = decimalLiteral(BigDecimal.ZERO)
        val debits = Case().When(Postings.direction eq 'D', Postings.amount).Else(zero).sum()
        val credits = Case().When(Postings.direction eq 'C', Postings.amount).Else(zero).sum()
        Postings.select(Postings.entry).groupBy(Postings.entry).having { debits neq credits }.map { it[Postings.entry].value }
    }

    /** Upsert: Exposed escribe `ON CONFLICT`, `ON DUPLICATE KEY` o `MERGE` según el motor (en jdbc lo traía el Dialect). */
    fun upsertRate(currency: String, rate: BigDecimal) {
        transaction(db) {
            FxRates.upsert {
                it[FxRates.currency] = currency
                it[FxRates.rate] = rate
            }
        }
    }

    fun rate(currency: String): BigDecimal? = transaction(db) {
        FxRates.selectAll().where { FxRates.currency eq currency }.singleOrNull()?.get(FxRates.rate)?.setScale(4, RoundingMode.HALF_EVEN)
    }

    /**
     * La versión con corrutinas: `suspendTransaction` (Exposed 1.x) suspende en vez de bloquear la corrutina que llama,
     * pero el driver sigue siendo JDBC: el hilo que ejecuta el SQL se bloquea igual (ver la guía).
     */
    suspend fun totalBalanceSuspending(currency: String): BigDecimal = suspendTransaction(db) {
        val total = Accounts.balance.sum()
        Accounts.select(total).where { Accounts.currency eq currency }.single()[total] ?: BigDecimal.ZERO.setScale(2)
    }

    private fun amount(value: BigDecimal): BigDecimal = value.setScale(2, RoundingMode.HALF_EVEN)

    private fun ResultRow.toAccount() = AccountRow(
        id = this[Accounts.id].value,
        currency = this[Accounts.currency].trim(),
        balance = amount(this[Accounts.balance]),
        status = this[Accounts.status],
    )
}
