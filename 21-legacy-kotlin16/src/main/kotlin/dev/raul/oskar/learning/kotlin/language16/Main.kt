package dev.raul.oskar.learning.kotlin.language16

import dev.raul.oskar.learning.kotlin.cases.ACC_EUR
import dev.raul.oskar.learning.kotlin.cases.ACC_OPS
import dev.raul.oskar.learning.kotlin.cases.ACC_USD
import dev.raul.oskar.learning.kotlin.cases.Money

fun main() {
    println("Kotlin ${KotlinVersion.CURRENT} · JDK ${System.getProperty("java.version")}")
    val t = Transfer(AccountId(ACC_USD), AccountId(ACC_OPS), Money.of("250.00"), "k-1")
    println("Válida: ${validate(t, Money.of("1000.00"), Money.of("500.00"))}")
    println("Sin fondos: ${validate(t, Money.of("100.00"), Money.of("500.00")).exceptionOrNull()?.message}")
    val audit = mutableListOf<String>()
    listOf(TransferError.SameAccount, TransferError.Duplicate).forEach { auditLine(it, audit) }
    println("Auditoría (Duplicate se pierde): $audit")
    println("Menor saldo: ${lowestBalance(mapOf(AccountId(ACC_USD) to Money.of("10.00"), AccountId(ACC_EUR) to Money.of("5.00")))}")
    println("Ventana: $IDEMPOTENCY_WINDOW · canal: ${channelOf("online")} · objeto: ${objectName(TransferError.Duplicate)}")
    println("Lambda: $accountLength · .class: ${classFileMajor(Transfer::class.java)}")
}
