package dev.raul.oskar.learning.kotlin.jooq

import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.money
import java.math.BigDecimal
import java.time.LocalDate

/** `./gradlew -p 04-data run -Plesson=jooq --args=postgres` (h2 por defecto; postgres y mysql piden su docker compose). */
fun main(args: Array<String>) {
    val db = when (args.firstOrNull() ?: "h2") {
        "postgres" -> checkNotNull(JooqDb.postgres()) { "PostgreSQL no responde: levanta docker/postgres" }
        "mysql" -> checkNotNull(JooqDb.mysql()) { "MySQL no responde: levanta docker/mysql" }
        else -> JooqDb.h2("demo")
    }
    db.use { ctx ->
        ctx.recreateSchema()
        val repo = JooqLedgerRepository(ctx)
        val ana = "ACC-00001234-82"
        val bea = "ACC-00005678-39"
        repo.openAccounts(listOf(AccountRow(ana, "USD", money("1000.00")), AccountRow(bea, "USD", money("250.00"))))
        (1..3).forEach { repo.transfer("k-$it", ana, bea, money("$it.00"), "Pago $it", LocalDate.of(2026, 10, 7)) }
        println("${db.dialect}: total USD = ${repo.totalBalance("USD")}")
        repo.movements(bea).forEach { println("  $it") }
        println("SQL de findAccount en ${db.dialect}: ${repo.findAccountSql(ana)}")

        val market = MarketAnalytics(ctx)
        market.insert(tickSeries("NVDA", BigDecimal("140.0000"), days = 3, perDay = 6, seed = 7))
        println("VWAP diario de NVDA:")
        market.dailyVwap("NVDA").forEach { println("  $it") }
        println("Media móvil de 3 ticks (primeros 5):")
        market.movingAverage("NVDA", 3).take(5).forEach { println("  $it") }
    }
}
