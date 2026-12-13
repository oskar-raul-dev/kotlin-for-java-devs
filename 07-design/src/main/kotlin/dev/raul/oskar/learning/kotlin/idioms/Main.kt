package dev.raul.oskar.learning.kotlin.idioms

import dev.raul.oskar.learning.kotlin.cases.Money
import java.nio.file.Path

/** `./gradlew -p 07-design run -Plesson=idioms` (corre desde 07-design: lee los fuentes de la lección). */
fun main() {
    println("Utilidad estática: ${MoneyUtils.format(Money.of("12.50"))} · extensión: ${Money.of("12.50").format()}")

    val account: BankAccount = SavingsAccount("ACC-00005678-39")
    println("Extensión por tipo declarado: ${account.kind()} (el objeto es un ahorro) · miembro: ${account.describe()}")

    val leaky = LeakyWatchlist().apply { add("NVDA") }
    val seen = leaky.symbols
    leaky.add("AAPL")
    println("Lista expuesta sin copiar, leída antes de agregar AAPL: $seen")

    println("Estado sellado: ${AccountStatus.Frozen("revisión").canDebit()} · banderas: ${FlaggedAccount("x").apply { frozen = true; closed = true }.canDebit()}")

    val dir = Path.of("src/main/kotlin/dev/raul/oskar/learning/kotlin/idioms")
    for (file in listOf("JavaStyle.kt", "Idiomatic.kt", "LegacyTransferService.kt")) {
        val report = review(dir.resolve(file))
        println("Revisión de $file: ${report.counts.filterValues { it > 0 }}")
    }

    val legacy = LegacyTransferService()
    legacy.openAccount("ACC-00001234-82", "USD", "1000.00")
    legacy.openAccount("ACC-00005678-39", "EUR", "250")
    println("Legado: ${legacy.transfer("k-1", "ACC-00001234-82", "ACC-00005678-39", "100", "USD", "2026-10-07")}")
    println(legacy.statement("ACC-00005678-39"))
}
