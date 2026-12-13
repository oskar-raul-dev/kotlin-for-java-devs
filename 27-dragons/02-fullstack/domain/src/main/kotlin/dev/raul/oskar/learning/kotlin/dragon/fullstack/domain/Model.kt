package dev.raul.oskar.learning.kotlin.dragon.fullstack.domain

import kotlinx.serialization.Serializable

// 🐉 2 · El modelo compartido entre backend y cliente: los dos casos unidos por el puente de liquidación
// (docs/Casos.md). Los montos van en centavos (Long) para que sean exactos en todas las plataformas. Esto ya está.

@Serializable enum class Side { BUY, SELL }

/** Una orden límite del Mercado. `clientOrderId` la hace idempotente: repetirla no crea otra. */
@Serializable
data class OrderRequest(
    val clientOrderId: String,
    val accountId: String,
    val ticker: String,
    val side: Side,
    val quantity: Long,
    val limitPriceCents: Long,
)

/** Una ejecución liquidada: el asiento del ledger del Banco que movió el efectivo entre comprador y vendedor. */
@Serializable
data class Execution(val ticker: String, val quantity: Long, val priceCents: Long, val buyerAccount: String, val sellerAccount: String, val journalEntryId: Long)

@Serializable
sealed interface OrderResult {
    @Serializable data class Accepted(val orderId: Long, val executions: List<Execution>) : OrderResult
    @Serializable data class Rejected(val reason: String) : OrderResult
}

@Serializable data class Balance(val accountId: String, val cents: Long)

@Serializable data class Position(val ticker: String, val quantity: Long)

@Serializable data class PriceUpdate(val ticker: String, val lastPriceCents: Long, val atMillis: Long)

/** Una línea de un asiento: D suma a la cuenta, C resta (la convención de `jdbc`). */
@Serializable data class Posting(val accountId: String, val direction: Char, val cents: Long)

@Serializable data class JournalEntry(val id: Long, val description: String, val postings: List<Posting>)
