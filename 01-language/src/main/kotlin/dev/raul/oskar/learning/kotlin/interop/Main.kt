package dev.raul.oskar.learning.kotlin.interop

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.exceptions.FxUnavailable
import dev.raul.oskar.learning.kotlin.exceptions.TransferService
import java.math.BigDecimal

fun main() {
    println("== Platform types ==")
    val table = LegacyRateTable()
    println("nombre de EUR: ${rawName(table, "EUR")}; de XXX: ${rawName(table, "XXX")} (un String! que es null)")
    println("el NPE salta lejos: ${runCatching { rawName(table, "XXX").length }.exceptionOrNull()}")
    println("con String declarado, salta en el borde: ${runCatching { requiredName(table, "XXX") }.exceptionOrNull()}")
    println("con String? y Elvis: ${nameOrCode(table, "XXX")}")

    println("\n== JSpecify y excepciones comprobadas ==")
    val legacy = LegacyFxClient(mapOf("USD/EUR" to BigDecimal("0.92")))
    println("findRate es BigDecimal?: ${legacy.findRate("USD", "GBP")}; con Elvis: ${legacy.rateOrOne("USD", "GBP")}")
    val service = TransferService(legacy.asFxRateClient(), mapOf("ACC-1" to Money.of("100.00"), "ACC-2" to Money.zero(Money.EUR)))
    service.transfer("k1", "ACC-1", "ACC-2", Money.of("10.00"))
    println("transferencia USD -> EUR con el cliente Java: ACC-2 tiene ${service.balanceOf("ACC-2")}")
    val error = runCatching { legacy.strict().rate(Money.EUR, Money.USD) }.exceptionOrNull() as FxUnavailable
    println("la IOException de Java llega como ${error::class.simpleName} (causa: ${error.cause?.message})")

    println("\n== Lo que Java ve de la API Kotlin ==")
    println("clase de las funciones de nivel superior: ${Class.forName("dev.raul.oskar.learning.kotlin.interop.BankApi").simpleName}")
    for (c in listOf(Fees::class.java, Rates::class.java, TransferOrder::class.java)) {
        println(c.simpleName + ":")
        (c.declaredConstructors.filter { java.lang.reflect.Modifier.isPublic(it.modifiers) && !it.isSynthetic }.map { it.toString() } +
            c.declaredMethods.filter { java.lang.reflect.Modifier.isPublic(it.modifiers) && !it.isSynthetic }.map { it.toString() })
            .sorted().forEach { println("  " + it.replace("dev.raul.oskar.learning.kotlin.", "")) }
    }
    println("FeePolicy.fee es default de Java: ${FeePolicy::class.java.getMethod("fee", Money::class.java).isDefault}")
    println("FxQuote es un record: ${FxQuote::class.java.isRecord}")
}
