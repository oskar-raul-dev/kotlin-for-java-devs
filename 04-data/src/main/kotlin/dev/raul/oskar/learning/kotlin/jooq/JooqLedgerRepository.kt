package dev.raul.oskar.learning.kotlin.jooq

import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.MovementRow
import dev.raul.oskar.learning.kotlin.jooq.generated.tables.references.ACCOUNT
import dev.raul.oskar.learning.kotlin.jooq.generated.tables.references.FX_RATE
import dev.raul.oskar.learning.kotlin.jooq.generated.tables.references.JOURNAL_ENTRY
import dev.raul.oskar.learning.kotlin.jooq.generated.tables.references.POSTING
import org.jooq.DSLContext
import org.jooq.Record4
import org.jooq.impl.DSL.coalesce
import org.jooq.impl.DSL.excluded
import org.jooq.impl.DSL.inline
import org.jooq.impl.DSL.lower
import org.jooq.impl.DSL.sum
import org.jooq.impl.DSL.`when`
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

/**
 * El ledger del Banco de `jdbc` con jOOQ, para compararlo con Exposed: el SQL se escribe casi igual que en la consola,
 * pero con tablas y columnas generadas, así que un nombre mal escrito o un tipo equivocado no compila.
 */
class JooqLedgerRepository(private val ctx: DSLContext) {

    /** Un INSERT con varias filas (`valuesOfRows`): un solo viaje a la base. */
    fun openAccounts(accounts: List<AccountRow>): Int =
        ctx.insertInto(ACCOUNT, ACCOUNT.ID, ACCOUNT.CURRENCY, ACCOUNT.BALANCE, ACCOUNT.STATUS)
            .apply { accounts.forEach { values(it.id, it.currency, it.balance, it.status) } }
            .execute()

    /**
     * `fetchOne` lanza `TooManyRowsException` si vienen dos filas: aquí la clave primaria garantiza una o ninguna.
     * El mapeo es una lambda y no `::AccountRow`: los `TableField` generados son `String?` (la columna puede ser nula
     * para jOOQ aunque el DDL diga NOT NULL), así que la referencia al constructor no encaja.
     */
    fun findAccount(id: String): AccountRow? =
        ctx.select(ACCOUNT.ID, ACCOUNT.CURRENCY, ACCOUNT.BALANCE, ACCOUNT.STATUS)
            .from(ACCOUNT)
            .where(ACCOUNT.ID.eq(id))
            .fetchOne()
            ?.toAccount()

    fun accounts(): List<AccountRow> =
        ctx.select(ACCOUNT.ID, ACCOUNT.CURRENCY, ACCOUNT.BALANCE, ACCOUNT.STATUS).from(ACCOUNT).orderBy(ACCOUNT.ID).fetch { it.toAccount() }

    /** `coalesce(sum(...), 0)` como en jdbc: SUM de cero filas es NULL. */
    fun totalBalance(currency: String): BigDecimal =
        ctx.select(coalesce(sum(ACCOUNT.BALANCE), BigDecimal.ZERO))
            .from(ACCOUNT)
            .where(ACCOUNT.CURRENCY.eq(currency))
            .fetchSingle()
            .value1()
            .setScale(2, RoundingMode.HALF_EVEN)

    /**
     * La transferencia en `transactionResult`: commit si el bloque termina, rollback si lanza. Dentro se usa el
     * `DSLContext` de la transacción (`tx.dsl()`), no el de afuera. `returningResult` pide el id generado (RETURNING en
     * PostgreSQL, getGeneratedKeys en MySQL).
     */
    fun transfer(key: String, from: String, to: String, amount: BigDecimal, description: String, bookedOn: LocalDate): Long =
        ctx.transactionResult { tx ->
            val db = tx.dsl()
            val entryId = db.insertInto(JOURNAL_ENTRY, JOURNAL_ENTRY.IDEMPOTENCY_KEY, JOURNAL_ENTRY.DESCRIPTION, JOURNAL_ENTRY.BOOKED_ON)
                .values(key, description, bookedOn)
                .returningResult(JOURNAL_ENTRY.ID)
                .fetchSingle()
                .value1()!!
            db.insertInto(POSTING, POSTING.ENTRY_ID, POSTING.ACCOUNT_ID, POSTING.DIRECTION, POSTING.AMOUNT)
                .values(entryId, from, "C", amount)
                .values(entryId, to, "D", amount)
                .execute()
            for ((account, delta) in listOf(from to amount.negate(), to to amount)) {
                val changed = db.update(ACCOUNT)
                    .set(ACCOUNT.BALANCE, ACCOUNT.BALANCE.plus(delta))              // relativa: balance = balance + ?
                    .where(ACCOUNT.ID.eq(account).and(ACCOUNT.STATUS.eq("OPEN")))
                    .execute()
                check(changed == 1) { "cuenta inexistente o no abierta: $account" }
            }
            entryId
        }

    /** El JOIN por la foreign key generada (`onKey()`): jOOQ sabe por qué columnas unir. */
    fun movements(accountId: String): List<MovementRow> =
        ctx.select(JOURNAL_ENTRY.ID, JOURNAL_ENTRY.DESCRIPTION, POSTING.DIRECTION, POSTING.AMOUNT)
            .from(POSTING).join(JOURNAL_ENTRY).onKey()
            .where(POSTING.ACCOUNT_ID.eq(accountId))
            .orderBy(JOURNAL_ENTRY.ID)
            .fetch { (id, description, direction, amount) -> MovementRow(id!!, description!!, direction!!.single(), amount!!.setScale(2)) }

    fun entriesMatching(fragment: String): List<String?> =
        ctx.select(JOURNAL_ENTRY.DESCRIPTION).from(JOURNAL_ENTRY)
            .where(lower(JOURNAL_ENTRY.DESCRIPTION).like("%${fragment.lowercase()}%"))
            .orderBy(JOURNAL_ENTRY.ID)
            .fetch(JOURNAL_ENTRY.DESCRIPTION)

    /** El invariante de la doble partida: `CASE` con `when`/`otherwise` y `HAVING`. */
    fun unbalancedEntries(): List<Long?> {
        val debits = sum(`when`(POSTING.DIRECTION.eq("D"), POSTING.AMOUNT).otherwise(inline(BigDecimal.ZERO)))
        val credits = sum(`when`(POSTING.DIRECTION.eq("C"), POSTING.AMOUNT).otherwise(inline(BigDecimal.ZERO)))
        return ctx.select(POSTING.ENTRY_ID).from(POSTING).groupBy(POSTING.ENTRY_ID).having(debits.ne(credits)).fetch(POSTING.ENTRY_ID)
    }

    /**
     * Upsert escrito una vez: `onConflict().doUpdate()` sale como ON CONFLICT en PostgreSQL, ON DUPLICATE KEY UPDATE en
     * MySQL y MERGE en H2. Escribirlo "a la jOOQ" no lo hace portable en todo: aquí sí, porque jOOQ lo emula.
     */
    fun upsertRate(currency: String, rate: BigDecimal): Int =
        ctx.insertInto(FX_RATE, FX_RATE.CURRENCY, FX_RATE.RATE)
            .values(currency, rate)
            .onConflict(FX_RATE.CURRENCY)
            .doUpdate()
            .set(FX_RATE.RATE, excluded(FX_RATE.RATE))
            .execute()

    fun rate(currency: String): BigDecimal? =
        ctx.select(FX_RATE.RATE).from(FX_RATE).where(FX_RATE.CURRENCY.eq(currency)).fetchOne(FX_RATE.RATE)?.setScale(4)

    /** El SQL que jOOQ mandaría para buscar una cuenta, en el dialecto de este contexto (sin ejecutarlo). */
    fun findAccountSql(id: String): String =
        ctx.renderInlined(ctx.select(ACCOUNT.ID, ACCOUNT.BALANCE).from(ACCOUNT).where(ACCOUNT.ID.eq(id)))

    private fun Record4<String?, String?, BigDecimal?, String?>.toAccount() =
        AccountRow(value1()!!, value2()!!.trim(), value3()!!.setScale(2, RoundingMode.HALF_EVEN), value4()!!)
}
