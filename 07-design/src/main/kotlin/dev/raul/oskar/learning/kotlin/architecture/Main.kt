package dev.raul.oskar.learning.kotlin.architecture

import dev.raul.oskar.learning.kotlin.architecture.adapters.IdempotentConsumer
import dev.raul.oskar.learning.kotlin.architecture.adapters.InMemoryOutbox
import dev.raul.oskar.learning.kotlin.architecture.adapters.InMemoryTradeSink
import dev.raul.oskar.learning.kotlin.architecture.adapters.JdbcAccountRepository
import dev.raul.oskar.learning.kotlin.architecture.application.OutboxRelay
import dev.raul.oskar.learning.kotlin.architecture.application.TransferUseCase
import dev.raul.oskar.learning.kotlin.architecture.domain.Account
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountId
import dev.raul.oskar.learning.kotlin.architecture.domain.market.MatchingEngine
import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Order
import dev.raul.oskar.learning.kotlin.cases.Side
import java.nio.file.Path
import java.sql.DriverManager

/** `./gradlew -p 07-design run -Plesson=architecture` (corre desde 07-design: revisa los fuentes del dominio). */
fun main() {
    val ana = AccountId("ACC-00001234-82")
    val bea = AccountId("ACC-00005678-39")
    DriverManager.getConnection("jdbc:h2:mem:architecture").use { conn ->
        val accounts = JdbcAccountRepository(conn).apply { createSchema() }
        accounts.save(Account.open(ana, Money.USD).apply { credit(Money.of("1000.00")) })
        accounts.save(Account.open(bea, Money.USD))
        val outbox = InMemoryOutbox()
        TransferUseCase(accounts, outbox).transfer(ana, bea, Money.of("100.00"))
        println("Saldos (adaptador JDBC): ${accounts.find(ana)?.balance} y ${accounts.find(bea)?.balance}")

        val consumer = IdempotentConsumer { println("  consumido: $it") }
        println("Entregados: ${OutboxRelay(outbox, consumer::consume).deliverPending()}, pendientes: ${outbox.pending().size}")
    }

    val trades = InMemoryTradeSink()
    MatchingEngine(trades).apply {
        submit(Order(1, "NVDA", Side.SELL, Money.of("141.00"), 5))
        submit(Order(2, "NVDA", Side.SELL, Money.of("140.50"), 5))
        submit(Order(3, "NVDA", Side.BUY, Money.of("141.00"), 8))
    }
    println("Ejecuciones: ${trades.trades}")

    val domain = Path.of("src/main/kotlin/dev/raul/oskar/learning/kotlin/architecture/domain")
    println("Imports prohibidos en el dominio: ${violations(kotlinSources(domain))}")
}
