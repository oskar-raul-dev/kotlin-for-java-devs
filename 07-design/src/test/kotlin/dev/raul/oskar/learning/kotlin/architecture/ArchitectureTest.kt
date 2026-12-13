package dev.raul.oskar.learning.kotlin.architecture

import dev.raul.oskar.learning.kotlin.architecture.adapters.IdempotentConsumer
import dev.raul.oskar.learning.kotlin.architecture.adapters.InMemoryAccountRepository
import dev.raul.oskar.learning.kotlin.architecture.adapters.InMemoryOutbox
import dev.raul.oskar.learning.kotlin.architecture.adapters.InMemoryTradeSink
import dev.raul.oskar.learning.kotlin.architecture.application.OutboxRelay
import dev.raul.oskar.learning.kotlin.architecture.application.TransferUseCase
import dev.raul.oskar.learning.kotlin.architecture.domain.Account
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountEvent
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountId
import dev.raul.oskar.learning.kotlin.architecture.domain.market.MatchingEngine
import dev.raul.oskar.learning.kotlin.architecture.domain.market.Trade
import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Order
import dev.raul.oskar.learning.kotlin.cases.Side
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ArchitectureTest {
    private val ana = AccountId("ACC-00001234-82")
    private val bea = AccountId("ACC-00005678-39")
    private val domainDir = Path.of("src/main/kotlin/dev/raul/oskar/learning/kotlin/architecture/domain")

    @Test
    fun `the domain imports nothing from Spring, JPA, JDBC or the outer layers`() {
        val sources = kotlinSources(domainDir)
        assertTrue(sources.size >= 3, "se esperaban los fuentes del dominio: ${sources.keys}")
        assertEquals(emptyMap(), violations(sources))
    }

    @Test
    fun `the rule catches a domain file that imports infrastructure`() {
        val bad = mapOf("Bad.kt" to listOf("package x", "import java.sql.Connection", "import jakarta.persistence.Entity", "import kotlin.math.max"))
        assertEquals(mapOf("Bad.kt" to listOf("import java.sql.Connection", "import jakarta.persistence.Entity")), violations(bad))
    }

    @Test
    fun `the aggregate guards its invariants and records events`() {
        val account = Account.open(ana, Money.USD)
        account.credit(Money.of("50.00"))
        assertFailsWith<IllegalStateException> { account.debit(Money.of("60.00")) }      // nunca negativo
        assertFailsWith<IllegalArgumentException> { account.credit(Money.of("1.00", Money.EUR)) }
        account.freeze("revisión")
        account.freeze("otra vez")                                                       // no emite dos veces
        assertFailsWith<IllegalStateException> { account.debit(Money.of("1.00")) }
        assertEquals(listOf("Credited", "Frozen"), account.pullEvents().map { it::class.simpleName })
        assertEquals(emptyList(), account.pullEvents())
    }

    @Test
    fun `value class ids reject malformed values`() {
        assertFailsWith<IllegalArgumentException> { AccountId("12345") }
    }

    @Test
    fun `the use case moves money through the ports and fills the outbox`() {
        val repo = InMemoryAccountRepository()
        repo.save(Account.open(ana, Money.USD).apply { credit(Money.of("100.00")) })
        repo.save(Account.open(bea, Money.USD))
        val outbox = InMemoryOutbox()
        TransferUseCase(repo, outbox).transfer(ana, bea, Money.of("30.00"))
        assertEquals(Money.of("70.00"), repo.find(ana)!!.balance)
        assertEquals(Money.of("30.00"), repo.find(bea)!!.balance)
        assertEquals(2, outbox.pending().size)
        assertIs<AccountEvent.Debited>(outbox.pending()[0])
    }

    @Test
    fun `the outbox delivers each event once to an idempotent consumer even when retried`() {
        val outbox = InMemoryOutbox()
        val events = listOf(AccountEvent.Credited(ana, Money.of("1.00")), AccountEvent.Debited(ana, Money.of("1.00")))
        outbox.append(events)
        val applied = mutableListOf<String>()
        val consumer = IdempotentConsumer { applied += it.eventId }
        var calls = 0
        // El publicador entrega el primer evento y "se cae" antes de que el relevo lo marque: el reintento lo repite.
        val flaky = OutboxRelay(outbox) { event ->
            consumer.consume(event)
            if (++calls == 1) error("se cayó la red después de entregar")
        }
        assertFailsWith<IllegalStateException> { flaky.deliverPending() }
        assertEquals(2, flaky.deliverPending())                                          // reintento: entrega los dos
        assertEquals(3, calls)                                                           // el primero llegó dos veces
        assertEquals(events.map { it.eventId }, applied)                                // pero se aplicó una sola vez
        assertEquals(emptyList(), outbox.pending())
    }

    @Test
    fun `a consumer that is not idempotent applies a retried event twice`() {
        val outbox = InMemoryOutbox().apply { append(listOf(AccountEvent.Credited(ana, Money.of("5.00")))) }
        var balance = Money.zero()
        var first = true
        val relay = OutboxRelay(outbox) { event ->
            balance += (event as AccountEvent.Credited).amount
            if (first) { first = false; error("timeout") }
        }
        runCatching { relay.deliverPending() }
        relay.deliverPending()
        assertEquals(Money.of("10.00"), balance)                                         // el crédito se aplicó dos veces
    }

    @Test
    fun `the matching engine is a pure core with price-time priority`() {
        val sink = InMemoryTradeSink()
        val engine = MatchingEngine(sink)
        engine.submit(Order(1, "NVDA", Side.SELL, Money.of("141.00"), 5))
        engine.submit(Order(2, "NVDA", Side.SELL, Money.of("140.50"), 5))
        engine.submit(Order(3, "NVDA", Side.SELL, Money.of("140.50"), 5))                // mismo precio, llegó después
        engine.submit(Order(4, "NVDA", Side.BUY, Money.of("141.00"), 12))
        assertEquals(
            listOf(Trade(4, 2, Money.of("140.50"), 5), Trade(4, 3, Money.of("140.50"), 5), Trade(4, 1, Money.of("141.00"), 2)),
            sink.trades,
        )
        assertEquals(Money.of("141.00"), engine.bestAsk())                               // quedan 3 de la orden 1
        engine.submit(Order(5, "NVDA", Side.BUY, Money.of("139.00"), 1))
        assertEquals(Money.of("139.00"), engine.bestBid())
    }

    @Test
    fun `internal is visible to the whole Gradle module, not just the domain package`() {
        // Account.restore es internal y esta prueba (otro paquete, otro source set del mismo módulo) la llama sin
        // problema, igual que los adaptadores: internal no es visibilidad de paquete.
        val restored = Account.restore(ana, Money.USD, Money.of("1.00"), dev.raul.oskar.learning.kotlin.architecture.domain.AccountStatus.OPEN, 7)
        assertEquals(7, restored.version)
    }
}
