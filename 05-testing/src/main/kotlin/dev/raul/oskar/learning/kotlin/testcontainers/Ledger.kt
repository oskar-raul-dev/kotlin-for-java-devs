package dev.raul.oskar.learning.kotlin.testcontainers

import dev.raul.oskar.learning.kotlin.cases.Money
import java.math.BigDecimal
import java.sql.Connection
import java.sql.SQLException

/**
 * Copia mínima del ledger de `04-data/jdbc` (sin dependencias entre secciones): cuentas, asientos con clave de
 * idempotencia y postings, con el DDL de cada motor. Solo lo que necesita la lección para correr el contrato contra
 * contenedores, incluida la actualización perdida y su arreglo con `SELECT … FOR UPDATE`.
 */
interface LedgerDialect {
    val name: String
    val createTables: List<String>

    /** Lo que ve una transacción abierta si otra confirma un cambio en la misma fila y ella vuelve a leer. */
    val rereadSeesOtherCommits: Boolean

    val dropTables: List<String> get() = listOf("posting", "journal_entry", "account").map { "DROP TABLE IF EXISTS $it" }
}

object PostgresLedger : LedgerDialect {
    override val name = "PostgreSQL"
    override val createTables = listOf(
        "CREATE TABLE account (id VARCHAR(20) PRIMARY KEY, currency CHAR(3) NOT NULL, balance NUMERIC(14,2) NOT NULL CHECK (balance >= 0))",
        "CREATE TABLE journal_entry (id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, idempotency_key VARCHAR(64) NOT NULL UNIQUE, description VARCHAR(200) NOT NULL)",
        """CREATE TABLE posting (id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, entry_id BIGINT NOT NULL REFERENCES journal_entry (id),
           account_id VARCHAR(20) NOT NULL REFERENCES account (id), direction CHAR(1) NOT NULL, amount NUMERIC(14,2) NOT NULL CHECK (amount > 0))""",
    )
    override val rereadSeesOtherCommits = true                 // READ COMMITTED: cada sentencia ve lo confirmado
}

object MysqlLedger : LedgerDialect {
    override val name = "MySQL"
    override val createTables = listOf(
        "CREATE TABLE account (id VARCHAR(20) PRIMARY KEY, currency CHAR(3) NOT NULL, balance DECIMAL(14,2) NOT NULL CHECK (balance >= 0))",
        "CREATE TABLE journal_entry (id BIGINT AUTO_INCREMENT PRIMARY KEY, idempotency_key VARCHAR(64) NOT NULL UNIQUE, description VARCHAR(200) NOT NULL)",
        """CREATE TABLE posting (id BIGINT AUTO_INCREMENT PRIMARY KEY, entry_id BIGINT NOT NULL, account_id VARCHAR(20) NOT NULL,
           direction CHAR(1) NOT NULL, amount DECIMAL(14,2) NOT NULL CHECK (amount > 0),
           FOREIGN KEY (entry_id) REFERENCES journal_entry (id), FOREIGN KEY (account_id) REFERENCES account (id))""",
    )
    override val rereadSeesOtherCommits = false                // REPEATABLE READ: la foto del primer SELECT
}

/** Transacción: commit si el bloque termina, rollback si lanza. */
inline fun <T> Connection.inTransaction(block: Connection.() -> T): T {
    autoCommit = false
    try {
        return block().also { commit() }
    } catch (e: Throwable) {
        rollback()
        throw e
    } finally {
        autoCommit = true
    }
}

class LedgerRepository(private val conn: Connection, private val dialect: LedgerDialect) {

    fun recreateSchema() = conn.createStatement().use { st -> (dialect.dropTables + dialect.createTables).forEach(st::execute) }

    fun openAccount(id: String, balance: Money) {
        conn.prepareStatement("INSERT INTO account (id, currency, balance) VALUES (?, ?, ?)").use { ps ->
            ps.setString(1, id); ps.setString(2, balance.currency.currencyCode); ps.setBigDecimal(3, balance.amount)
            ps.executeUpdate()
        }
    }

    fun balance(id: String): Money? = conn.balanceOf(id)

    /** La transferencia como asiento de doble partida, todo o nada, con actualizaciones **relativas**. */
    fun transfer(key: String, from: String, to: String, amount: Money, description: String): Unit = conn.inTransaction {
        val entryId = prepareStatement("INSERT INTO journal_entry (idempotency_key, description) VALUES (?, ?)", arrayOf("id")).use { ps ->
            ps.setString(1, key); ps.setString(2, description); ps.executeUpdate()
            ps.generatedKeys.use { it.next(); it.getLong(1) }
        }
        for ((account, direction, delta) in listOf(Triple(from, "C", amount.amount.negate()), Triple(to, "D", amount.amount))) {
            prepareStatement("INSERT INTO posting (entry_id, account_id, direction, amount) VALUES (?, ?, ?, ?)").use { ps ->
                ps.setLong(1, entryId); ps.setString(2, account); ps.setString(3, direction); ps.setBigDecimal(4, amount.amount)
                ps.executeUpdate()
            }
            prepareStatement("UPDATE account SET balance = balance + ? WHERE id = ?").use { ps ->
                ps.setBigDecimal(1, delta); ps.setString(2, account)
                if (ps.executeUpdate() != 1) throw SQLException("cuenta inexistente: $account")
            }
        }
    }
}

/** Lee el saldo en la conexión dada (dentro de la transacción que tenga abierta). */
fun Connection.balanceOf(id: String, forUpdate: Boolean = false): Money? =
    prepareStatement("SELECT balance FROM account WHERE id = ?" + if (forUpdate) " FOR UPDATE" else "").use { ps ->
        ps.setString(1, id)
        ps.executeQuery().use { rs -> if (rs.next()) Money.of(rs.getBigDecimal(1)) else null }
    }

/** Escritura **absoluta** del saldo: la mitad de "leer, restar en la app, escribir" (lo que pierde actualizaciones). */
fun Connection.writeBalance(id: String, balance: BigDecimal) {
    prepareStatement("UPDATE account SET balance = ? WHERE id = ?").use { ps ->
        ps.setBigDecimal(1, balance); ps.setString(2, id); ps.executeUpdate()
    }
}
