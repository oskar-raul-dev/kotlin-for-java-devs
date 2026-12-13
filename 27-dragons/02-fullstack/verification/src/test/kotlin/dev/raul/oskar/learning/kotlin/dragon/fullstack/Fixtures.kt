package dev.raul.oskar.learning.kotlin.dragon.fullstack

import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.JournalEntry
import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.OrderRequest
import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.Side

fun buy(id: String, account: String, qty: Long, limit: Long, ticker: String = "ACME") = OrderRequest(id, account, ticker, Side.BUY, qty, limit)
fun sell(id: String, account: String, qty: Long, limit: Long, ticker: String = "ACME") = OrderRequest(id, account, ticker, Side.SELL, qty, limit)

/** Un asiento está balanceado si sus débitos suman lo mismo que sus créditos. */
fun JournalEntry.isBalanced(): Boolean =
    postings.filter { it.direction == 'D' }.sumOf { it.cents } == postings.filter { it.direction == 'C' }.sumOf { it.cents }
