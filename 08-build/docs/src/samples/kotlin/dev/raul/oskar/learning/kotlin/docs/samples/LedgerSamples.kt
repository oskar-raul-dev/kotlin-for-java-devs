package dev.raul.oskar.learning.kotlin.docs.samples

import dev.raul.oskar.learning.kotlin.docs.InMemoryLedger
import dev.raul.oskar.learning.kotlin.docs.Money

/** Ejemplos de [dev.raul.oskar.learning.kotlin.docs.LedgerPort]. */
object LedgerSamples {
    fun transfer(): Long {
        val ledger = InMemoryLedger(mapOf("ACC-1" to Money.of("100.00"), "ACC-2" to Money.of("0.00")))
        val entry = ledger.transfer("ACC-1", "ACC-2", Money.of("30.00"))
        check(ledger.balance("ACC-1") == Money.of("70.00"))
        return entry
    }
}
