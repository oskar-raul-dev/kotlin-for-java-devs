package dev.raul.oskar.learning.kotlin.exposed

import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.money
import dev.raul.oskar.learning.kotlin.jdbc.mysql.mysqlConfig
import dev.raul.oskar.learning.kotlin.jdbc.postgres.postgresConfig
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

/** `./gradlew -p 04-data run -Plesson=exposed --args=postgres` (h2 por defecto; postgres y mysql piden su docker compose). */
fun main(args: Array<String>) {
    val db = when (args.firstOrNull() ?: "h2") {
        "postgres" -> postgresConfig.also { check(it.isReachable()) { "PostgreSQL no responde: levanta docker/postgres" } }.exposed()
        "mysql" -> mysqlConfig.also { check(it.isReachable()) { "MySQL no responde: levanta docker/mysql" } }.exposed()
        else -> h2Database("demo")
    }
    val ana = "ACC-00001234-82"
    val bea = "ACC-00005678-39"
    val day = LocalDate.of(2026, 10, 7)

    val repo = ExposedLedgerRepository(db)
    repo.recreateSchema()
    repo.openAccounts(listOf(AccountRow(ana, "USD", money("1000.00")), AccountRow(bea, "USD", money("250.00"))))
    (1..3).forEach { repo.transfer("k-$it", ana, bea, money("$it.00"), "Pago $it", day) }
    println("DSL (${db.vendor}): total USD = ${repo.totalBalance("USD")}")
    repo.accounts().forEach { println("  $it") }
    repo.movements(bea).forEach { println("  $it") }
    repo.upsertRate("EUR", money("1.08"))
    repo.upsertRate("EUR", money("1.09"))
    println("EUR después de dos upserts: ${repo.rate("EUR")}")
    println("Con corrutinas: ${runBlocking { repo.totalBalanceSuspending("USD") }}")

    val dao = DaoLedger(db)
    val (lazy, lazySelects) = dao.descriptionsNPlusOne(bea)
    val (eager, eagerSelects) = dao.descriptionsEager(bea)
    println("DAO, N+1: $lazySelects SELECT para $lazy")
    println("DAO, with(): $eagerSelects SELECT para $eager")
    println("Caché de la transacción (entidad tras UPDATE con el DSL, tras refresh): ${dao.staleAfterDslUpdate(ana, money("1.00"))}")
}
