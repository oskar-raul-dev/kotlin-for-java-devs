package dev.raul.oskar.learning.kotlin.fp

import dev.raul.oskar.learning.kotlin.cases.Money
import java.io.IOException
import java.math.BigDecimal

/** `./gradlew -p 07-design run -Plesson=fp` */
fun main() {
    val bad = RawTransferRequest(from = "ACC-1", to = "ACC-00005678-39", amount = "-5", currency = "XYZ")
    println("Primer error: ${validateFirst(bad)}")
    println("Todos los errores: ${validateAll(bad)}")

    val ana = AccountId("ACC-00001234-82")
    val bea = AccountId("ACC-00005678-39")
    val service = FunctionalTransferService(
        listOf(Account(ana, Money.of("1000.00")), Account(bea, Money.of("250.00", Money.EUR))),
    ) { from, to -> if (to == Money.EUR) BigDecimal("0.92") else throw IOException("sin tasa $from/$to") }
    listOf(
        RawTransferRequest(ana.value, bea.value, "100.00", "USD"),
        RawTransferRequest(ana.value, bea.value, "5000.00", "USD"),
        RawTransferRequest(bea.value, ana.value, "10.00", "GBP"),
        bad,
    ).forEach { println("${it.amount} ${it.currency} → ${service.respond(it)}") }

    val profile = AccountProfile("ACC-00001234-82", Owner("Ana", "ana@example.com"), Limits(Money.of("500.00"), Money.of("5000.00")))
    println("Optics: ${raiseDailyLimit(profile, Money.of("250.00")).limits} · correo: ${ownerEmail.get(profile)}")
}
