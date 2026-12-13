package dev.raul.oskar.learning.kotlin.compilerplugins

import java.lang.reflect.Modifier

/** `./gradlew -p 06-compiler :compilerplugins:run --console=plain`: el efecto de cada plugin, en runtime. */
fun main() {
    println("all-open:  TransferService final? ${Modifier.isFinal(TransferService::class.java.modifiers)} · " +
        "ReportService final? ${Modifier.isFinal(ReportService::class.java.modifiers)}")

    val entity = AccountEntity::class.java.getDeclaredConstructor().newInstance()
    println("no-arg:    AccountEntity() por reflexión → id=${entity.idOrNull()}, status=${entity.statusOrNull()} (¡null en un String!)")

    val json = toJson(TransferRequest("ACC-00001234-82", "ACC-00005678-39", 12_550))
    println("serialization: $json → ${fromJson(json)}")

    println("power-assert:")
    println(runCatching { debit(balanceCents = 1_000, amountCents = 2_500) }.exceptionOrNull()?.message)
}

// Leer como Any? lo que el constructor de no-arg dejó en null, sin que Kotlin inserte una comprobación que lance.
private fun AccountEntity.idOrNull(): Any? = AccountEntity::class.java.getDeclaredField("id").apply { isAccessible = true }.get(this)
private fun AccountEntity.statusOrNull(): Any? = AccountEntity::class.java.getDeclaredField("status").apply { isAccessible = true }.get(this)
