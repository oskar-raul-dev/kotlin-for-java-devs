package dev.raul.oskar.learning.kotlin.r2dbc

import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.money
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

/** `./gradlew -p 04-data run -Plesson=r2dbc --args=postgres` (h2 por defecto; postgres y mysql piden su docker compose). */
fun main(args: Array<String>) = runBlocking {
    val (config, dialect) = when (args.firstOrNull() ?: "h2") {
        "postgres" -> postgresR2dbcConfig to PostgresR2dbc
        "mysql" -> mysqlR2dbcConfig to MySqlR2dbc
        else -> h2Config("demo") to H2R2dbc
    }
    val pool = config.pool()
    try {
        check(pool.isReachable()) { "${dialect.name} no responde en ${config.url}: levanta su docker compose" }
        val repo = R2dbcLedgerRepository(pool, dialect)
        repo.recreateSchema()
        repo.openAccounts(listOf(AccountRow("ACC-00001234-82", "USD", money("1000.00")), AccountRow("ACC-00005678-39", "USD", money("250.00"))))
        val day = LocalDate.of(2026, 10, 7)
        (1..3).forEach { repo.transfer("k-$it", "ACC-00001234-82", "ACC-00005678-39", money("$it.00"), "Pago $it", day) }
        println("${dialect.name}: total USD = ${repo.totalBalance("USD")}")
        repo.accounts().collect { println("  $it") }
        println("Primeros dos movimientos (el flow se cancela y la conexión vuelve al pool):")
        repo.movements("ACC-00005678-39").take(2).collect { println("  $it") }
        println("Asientos desbalanceados: ${repo.unbalancedEntries()}")
    } finally {
        pool.disposeLater().block()
    }
}
