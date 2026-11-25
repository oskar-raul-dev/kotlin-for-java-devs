package dev.raul.oskar.learning.kotlin.inline

import dev.raul.oskar.learning.kotlin.exceptions.FxRateClient
import java.math.BigDecimal
import java.util.Currency

fun main() {
    val alice = AccountId("ACC-00001234-82")
    val bob = AccountId("ACC-00005678-39")

    println("== value class ==")
    val ledger = InMemoryLedger()
    ledger.open(alice, Cents(100_000))
    ledger.open(bob)
    println("saldo de $alice después de transferir 250.00: ${ledger.transfer(alice, bob, Cents(25_000))}")
    println("métodos de InMemoryLedger en la JVM:")
    InMemoryLedger::class.java.declaredMethods.filter { !it.isSynthetic }.sortedBy { it.name }.forEach { m ->
        println("  ${m.name}(${m.parameterTypes.joinToString { it.simpleName }})")
    }
    val boxed: Any = Cents(5)
    println("un Cents visto como Any es un objeto: ${boxed.javaClass.name}")

    println("\n== Returns ==")
    val balances = mapOf(alice to Cents(10), bob to Cents(-5))
    println("primera cuenta sobregirada (return no local): ${firstOverdrawn(balances)}")
    println("sobregiradas (return@forEach): ${overdrawnAccounts(balances)}")
    println("hasta el límite (break/continue en lambda [2.2]): ${postUntilLimit(listOf(Cents(40), Cents(0), Cents(50), Cents(30)), Cents(100))}")

    println("\n== Utilidades inline ==")
    val result = measured({ println("  midió $it") }) { (1..1_000).sum() }
    println("measured devolvió $result")
    val rate = retrying(3, onRetry = { attempt, e -> println("  intento $attempt falló: ${e.message}") }) { attempt ->
        if (attempt < 3) error("timeout") else BigDecimal("0.92")
    }
    println("retrying devolvió $rate")
    val flaky = FxRateClient { _, _ -> error("servicio caído") }
    val safe = flaky.withFallback { _, _ -> BigDecimal.ONE }
    println("withFallback (crossinline): ${safe.rate(Currency.getInstance("USD"), Currency.getInstance("EUR"))}")
    val trail = mutableListOf<() -> String>()
    audited(trail, { "transferencia de $alice a $bob" }) { ledger.transfer(alice, bob, Cents(100)) }
    println("audited guardó la lambda noinline y se invoca después: ${trail.single()()}")

    println("\n== Contratos ==")
    val postings: List<Posting>? = listOf(Posting(alice, Cents(500)), Posting(bob, Cents(-500)))
    requireBalanced(postings)
    println("después de requireBalanced, smart cast a List: ${postings.size} movimientos")
    val missing: String? = null
    if (lyingIsPresent(missing)) {
        println("el contrato falso promete no nulo: ${runCatching { missing.length }.exceptionOrNull()}")
    }
}
