package dev.raul.oskar.learning.kotlin.exposed

import org.jetbrains.exposed.v1.core.SqlLogger
import org.jetbrains.exposed.v1.core.Transaction
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.statements.StatementContext
import org.jetbrains.exposed.v1.core.statements.expandArgs
import org.jetbrains.exposed.v1.dao.load
import org.jetbrains.exposed.v1.dao.with
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Guarda cada sentencia que Exposed manda a la base, con sus parámetros ya puestos. Sirve para contar consultas (N+1)
 * y para guardar el SQL que genera cada operación (lo pide el ⚡). Se registra por transacción con `addLogger`.
 */
class SqlRecorder : SqlLogger {
    private val recorded = mutableListOf<String>()
    val statements: List<String> get() = recorded.toList()

    override fun log(context: StatementContext, transaction: Transaction) {
        recorded += context.expandArgs(transaction)
    }

    fun selects(): Int = recorded.count { it.trimStart().startsWith("SELECT", ignoreCase = true) }
}

/** Operaciones del ledger con la capa DAO, para compararlas con el DSL y mostrar sus trampas. */
class DaoLedger(private val db: Database) {

    /** Abrir una cuenta: `new(id) { }` es un INSERT que Exposed manda al terminar el bloque (o antes de una consulta). */
    fun open(id: String, currency: String, balance: BigDecimal): Unit = transaction(db) {
        AccountEntity.new(id) {
            this.currency = currency
            this.balance = balance
        }
    }

    /** Un asiento con sus dos líneas, con entidades. El saldo aquí se escribe ABSOLUTO (leer, sumar, escribir). */
    fun transfer(key: String, from: String, to: String, amount: BigDecimal, description: String, day: LocalDate): Long = transaction(db) {
        val source = AccountEntity[from]
        val target = AccountEntity[to]
        val entry = JournalEntryEntity.new {
            idempotencyKey = key
            this.description = description
            bookedOn = day
        }
        PostingEntity.new { this.entry = entry; account = source; direction = 'C'; this.amount = amount }
        PostingEntity.new { this.entry = entry; account = target; direction = 'D'; this.amount = amount }
        source.balance -= amount
        target.balance += amount
        entry.id.value
    }

    /**
     * N+1: una consulta para las líneas de la cuenta y **una más por línea** para su asiento (`posting.entry`).
     * Devuelve las descripciones y cuántos SELECT hizo.
     */
    fun descriptionsNPlusOne(accountId: String): Pair<List<String>, Int> = recorded { _ ->
        PostingEntity.find { Postings.account eq accountId }.sortedBy { it.id.value }.map { it.entry.description }
    }

    /** Lo mismo con carga ansiosa: `with(PostingEntity::entry)` trae todos los asientos en **una** consulta más. */
    fun descriptionsEager(accountId: String): Pair<List<String>, Int> = recorded { _ ->
        PostingEntity.find { Postings.account eq accountId }.with(PostingEntity::entry).sortedBy { it.id.value }.map { it.entry.description }
    }

    /** `load(AccountEntity::postings)`: la colección del lado "uno", precargada. */
    fun postingCount(accountId: String): Int = transaction(db) {
        AccountEntity.findById(accountId)?.load(AccountEntity::postings)?.postings?.count()?.toInt() ?: 0
    }

    /**
     * La trampa de la caché: dentro de una transacción, la entidad ya cargada no ve un UPDATE hecho con el DSL. Devuelve
     * (saldo de la entidad tras el UPDATE, saldo tras `refresh()`).
     */
    fun staleAfterDslUpdate(accountId: String, newBalance: BigDecimal): Pair<BigDecimal, BigDecimal> = transaction(db) {
        val account = AccountEntity[accountId]
        account.balance                                            // cargada y en la caché de la transacción
        Accounts.update({ Accounts.id eq accountId }) { it[balance] = newBalance }
        val stale = account.balance
        account.refresh(flush = false)
        stale to account.balance
    }

    private fun <T> recorded(block: Transaction.(SqlRecorder) -> T): Pair<T, Int> = transaction(db) {
        val recorder = SqlRecorder()
        addLogger(recorder)
        block(recorder) to recorder.selects()
    }
}
