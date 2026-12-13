package dev.raul.oskar.learning.kotlin.gof

import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Order
import dev.raul.oskar.learning.kotlin.cases.Side
import dev.raul.oskar.learning.kotlin.cases.Tick
import dev.raul.oskar.learning.kotlin.gof.java.CommissionsJava
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.async
import kotlinx.coroutines.yield
import java.math.BigDecimal

/** `./gradlew -p 07-design run -Plesson=gof` */
fun main() = runBlocking {
    val order = Order(1, "NVDA", Side.BUY, Money.of("140.00"), 10)
    println("Strategy Kotlin: ${percentOf("0.5").commission(order)} · Java: ${CommissionsJava.Percent("0.5").commission(order)}")
    println("Una lambda en un log: $flat · un enum: ${NamedCommission.FLAT}")

    val book = listOf(
        OrderCommand.Place(order),
        OrderCommand.Place(order.copy(id = 2, side = Side.SELL, price = Money.of("141.00"))),
        OrderCommand.Amend(1, Money.of("140.50")),
        OrderCommand.Cancel(2),
    ).onEach { println("  ${it.describe()}") }.fold(emptyMap<Long, Order>()) { acc, cmd -> acc.apply(cmd) }
    println("Libro tras los comandos: ${book.values}")

    val audit = mutableListOf<String>()
    val ledger = AuditedLedger(InMemoryLedger(), audit)
    ledger.post("ACC-00001234-82", Money.of("100.00"))
    println("Decorator con by: saldo ${ledger.balance("ACC-00001234-82")}, auditoría $audit")

    println("Factory con invoke: ${Ticker("nvda")} — ¿la misma instancia? ${Ticker("nvda") === Ticker.of(" NVDA ")}")

    val feed = PriceFeed()
    val alert = async { feed.alertsAbove("NVDA", BigDecimal("150")).first() }
    yield()
    launch { listOf("149.00", "151.25").forEach { feed.publish(Tick("NVDA", BigDecimal(it))); yield() } }
    println("Observer con StateFlow: ${alert.await()}")
}
