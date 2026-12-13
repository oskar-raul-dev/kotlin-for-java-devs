package dev.raul.oskar.learning.kotlin.exposed

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.dao.id.IdTable
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import org.jetbrains.exposed.v1.core.greater
import org.jetbrains.exposed.v1.core.greaterEq
import org.jetbrains.exposed.v1.javatime.date
import java.math.BigDecimal

// El esquema del ledger de jdbc, escrito en Kotlin. Cada `object` es una tabla y cada propiedad una columna tipada:
// `Accounts.balance` es un `Column<BigDecimal>`, y el compilador no deja compararla con un String. SchemaUtils genera
// el DDL de cada motor desde aquí (en jdbc, cada Dialect lo traía escrito a mano).

/** Las cuentas: la clave es el número de cuenta (String), no un autoincremento, así que es un `IdTable<String>`. */
object Accounts : IdTable<String>("account") {
    override val id = varchar("id", 20).entityId()
    val currency = varchar("currency", 3)

    /** `decimal(14, 2)`: exacto, como NUMERIC(14,2) en jdbc. El CHECK lo crea SchemaUtils en los tres motores. */
    val balance = decimal("balance", 14, 2).check("balance_not_negative") { it greaterEq BigDecimal.ZERO }
    val status = varchar("status", 10).default("OPEN")
    override val primaryKey = PrimaryKey(id)
}

/** Los asientos: `LongIdTable` trae la columna `id` autoincremental (IDENTITY o AUTO_INCREMENT según el motor). */
object JournalEntries : LongIdTable("journal_entry") {
    val idempotencyKey = varchar("idempotency_key", 64).uniqueIndex()
    val description = varchar("description", 200)
    val bookedOn = date("booked_on")
}

/** Las líneas de un asiento: `reference` crea la columna y su foreign key. `char("direction")` es un `Column<Char>`. */
object Postings : LongIdTable("posting") {
    val entry = reference("entry_id", JournalEntries)
    val account = reference("account_id", Accounts)
    val direction = char("direction")
    val amount = decimal("amount", 14, 2).check("amount_positive") { it greater BigDecimal.ZERO }
}

/** Tasas de cambio: una tabla sin `id` propio (`Table`, no `IdTable`), con la moneda como clave. */
object FxRates : Table("fx_rate") {
    val currency = varchar("currency", 3)
    val rate = decimal("rate", 12, 4)
    override val primaryKey = PrimaryKey(currency)
}

/** En orden de creación (las foreign keys apuntan hacia atrás); para borrar, al revés. */
val ledgerTables = arrayOf(Accounts, JournalEntries, Postings, FxRates)
