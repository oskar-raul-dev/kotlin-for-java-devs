package dev.raul.oskar.learning.kotlin.springdata

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.math.BigDecimal

/** Una fila del extracto: una `data class` que `JdbcClient` llena por constructor (por nombre de columna). */
data class StatementLine(val entryId: Long, val description: String, val direction: String, val amount: BigDecimal)

/**
 * Para reportes, SQL directo con `JdbcClient` (Spring 6.1+): sin entidades, sin contexto de persistencia, sin carga
 * perezosa. Convive con JPA en la misma aplicación porque usa el mismo `DataSource` (y la misma transacción si la hay).
 */
@Component
class StatementQueries(private val jdbc: JdbcClient) {
    fun statement(accountId: String): List<StatementLine> = jdbc.sql(
        """
        select e.id as entry_id, e.description, p.direction, p.amount
        from posting p join journal_entry e on e.id = p.entry_id
        where p.account_id = :account order by e.id
        """.trimIndent(),
    ).param("account", accountId).query(StatementLine::class.java).list().filterNotNull()
    // Spring 7 está anotado con JSpecify y Kotlin lo lee: `query(Class<T>)` admite T nullable, así que `list()` da
    // `List<StatementLine?>` y no compila como `List<StatementLine>` (medido). `filterNotNull()` lo dice explícito.
}
