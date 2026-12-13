package dev.raul.oskar.learning.kotlin.architecture.adapters

import dev.raul.oskar.learning.kotlin.architecture.domain.Account
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountEvent
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountId
import dev.raul.oskar.learning.kotlin.architecture.domain.AccountRepository
import dev.raul.oskar.learning.kotlin.architecture.domain.ConcurrentModification
import dev.raul.oskar.learning.kotlin.architecture.domain.Outbox
import dev.raul.oskar.learning.kotlin.architecture.domain.market.Trade
import dev.raul.oskar.learning.kotlin.architecture.domain.market.TradeSink

/** Adaptador en memoria del puerto de cuentas: guarda una foto y la versión, como haría una base. */
class InMemoryAccountRepository : AccountRepository {
    private data class Row(val account: Account, val version: Long)
    private val rows = mutableMapOf<AccountId, Row>()

    override fun find(id: AccountId): Account? = rows[id]?.let { (a, v) -> Account.restore(a.id, a.currency, a.balance, a.status, v) }

    override fun save(account: Account) {
        val current = rows[account.id]?.version ?: 0
        if (current != account.version) throw ConcurrentModification("${account.id.value}: versión ${account.version}, en la base $current")
        rows[account.id] = Row(Account.restore(account.id, account.currency, account.balance, account.status, current + 1), current + 1)
    }
}

class InMemoryOutbox : Outbox {
    private val events = linkedMapOf<String, AccountEvent>()
    private val delivered = mutableSetOf<String>()
    override fun append(events: List<AccountEvent>) = events.forEach { this.events[it.eventId] = it }
    override fun pending(): List<AccountEvent> = events.values.filter { it.eventId !in delivered }
    override fun markDelivered(eventId: String) {
        delivered += eventId
    }
}

class InMemoryTradeSink : TradeSink {
    val trades = mutableListOf<Trade>()
    override fun record(trade: Trade) {
        trades += trade
    }
}

/** Un consumidor que recuerda los `eventId` ya procesados: entregar dos veces no aplica dos veces. */
class IdempotentConsumer(private val apply: (AccountEvent) -> Unit) {
    private val seen = mutableSetOf<String>()
    fun consume(event: AccountEvent) {
        if (seen.add(event.eventId)) apply(event)
    }
}
