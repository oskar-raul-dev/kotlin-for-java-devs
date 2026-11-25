package dev.raul.oskar.learning.kotlin.delegation

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.oop.AccountStatus
import java.math.BigDecimal

fun main() {
    println("== Delegación de clase ==")
    val audit = mutableListOf<String>()
    val ledger = AuditedLedger(SimpleLedger(), audit)
    ledger.post(Entry("ACC-1", Money.of("100.00"), "depósito"))
    ledger.postAll(listOf(Entry("ACC-1", Money.of("-30.00"), "retiro")))
    println("saldo: ${ledger.balance("ACC-1")}; auditados: $audit (el de postAll no pasó por el post auditado)")
    val fixedAudit = mutableListOf<String>()
    AuditedLedgerFixed(SimpleLedger(), fixedAudit).postAll(listOf(Entry("ACC-1", Money.of("5.00"), "abono")))
    println("con postAll sobrescrito: $fixedAudit")

    println("\n== lazy ==")
    val cache = RateCache { println("  cargando tasas…"); mapOf("EUR" to BigDecimal("0.92"), "GBP" to BigDecimal("0.79")) }
    println("antes del primer acceso: ${cache.loads} cargas")
    println("tasas: ${cache.rates}; monedas: ${cache.currencies}; cargas: ${cache.loads}")

    println("\n== by map y vetoable ==")
    val limits = AccountLimits(mapOf("currency" to "USD", "perTransfer" to 50_000L, "daily" to 200_000L))
    limits.daily = -1
    println("límites: ${limits.currency}, por transferencia ${limits.perTransfer}, diario ${limits.daily} (el -1 se vetó)")
    val broken = AccountLimits(mapOf("currency" to "USD", "perTransfer" to "50000", "daily" to 0L))
    println("un valor con el tipo equivocado falla al leer: ${runCatching { broken.perTransfer }.exceptionOrNull()}")

    println("\n== observable y campo de respaldo [2.4] ==")
    val account = Account("ACC-1")
    account.status = AccountStatus.FROZEN
    account.status = AccountStatus.OPEN
    println("historial: ${account.history}")

    println("\n== Delegados propios ==")
    val log = mutableListOf<String>()
    TransferDraft(log).apply { to = "ACC-2"; cents = 1_500; cents = 1_500 }
    println("rastro: $log")
    println("banderas: ${FeatureFlags(mapOf("instantTransfers" to "true", "fxFallback" to "false")).instantTransfers}")
    println("clave que falta: ${runCatching { FeatureFlags(mapOf("instantTransfers" to "true")) }.exceptionOrNull()}")
}
