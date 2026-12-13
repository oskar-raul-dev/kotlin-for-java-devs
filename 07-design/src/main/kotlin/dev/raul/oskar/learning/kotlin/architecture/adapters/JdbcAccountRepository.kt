package dev.raul.oskar.learning.kotlin.architecture.adapters

import dev.raul.oskar.learning.kotlin.architecture.domain.Account
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountId
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountRepository
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountStatus
import dev.raul.oskar.learning.kotlin.architecture.domain.ConcurrentModification
import dev.raul.oskar.learning.kotlin.cases.Money
import java.sql.Connection
import java.util.Currency

/**
 * Adaptador JDBC del puerto de cuentas. El mapeo fila ↔ agregado vive aquí: el agregado no sabe que existe una tabla
 * (ni anotaciones de JPA, ni constructor vacío, ni `allopen`). Bloqueo optimista con la columna `version`.
 */
class JdbcAccountRepository(private val conn: Connection) : AccountRepository {

    fun createSchema() {
        conn.createStatement().use {
            it.execute("DROP TABLE IF EXISTS account")
            it.execute(
                "CREATE TABLE account (id VARCHAR(20) PRIMARY KEY, currency CHAR(3) NOT NULL, " +
                    "balance NUMERIC(14,2) NOT NULL CHECK (balance >= 0), status VARCHAR(10) NOT NULL, version BIGINT NOT NULL)",
            )
        }
    }

    override fun find(id: AccountId): Account? =
        conn.prepareStatement("SELECT currency, balance, status, version FROM account WHERE id = ?").use { ps ->
            ps.setString(1, id.value)
            ps.executeQuery().use { rs ->
                if (!rs.next()) null
                else {
                    val currency = Currency.getInstance(rs.getString(1).trim())
                    Account.restore(id, currency, Money.of(rs.getBigDecimal(2), currency), AccountStatus.valueOf(rs.getString(3)), rs.getLong(4))
                }
            }
        }

    override fun save(account: Account) {
        val changed = if (account.version == 0L && find(account.id) == null) {
            conn.prepareStatement("INSERT INTO account (id, currency, balance, status, version) VALUES (?, ?, ?, ?, 1)").use { ps ->
                ps.setString(1, account.id.value)
                ps.setString(2, account.currency.currencyCode)
                ps.setBigDecimal(3, account.balance.amount)
                ps.setString(4, account.status.name)
                ps.executeUpdate()
            }
        } else {
            conn.prepareStatement("UPDATE account SET balance = ?, status = ?, version = version + 1 WHERE id = ? AND version = ?").use { ps ->
                ps.setBigDecimal(1, account.balance.amount)
                ps.setString(2, account.status.name)
                ps.setString(3, account.id.value)
                ps.setLong(4, account.version)
                ps.executeUpdate()
            }
        }
        if (changed != 1) throw ConcurrentModification("${account.id.value}: versión ${account.version} ya no está en la base")
    }
}
