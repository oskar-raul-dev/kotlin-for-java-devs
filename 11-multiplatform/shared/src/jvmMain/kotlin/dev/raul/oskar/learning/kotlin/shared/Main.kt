package dev.raul.oskar.learning.kotlin.shared

import kotlinx.coroutines.runBlocking
import kotlin.time.Instant

/** `./gradlew -p 11-multiplatform :shared:jvmRun`: el módulo compartido con una fuente falsa (sin red real). Está en jvmMain: `runBlocking` no existe en JS ni Wasm. */
fun main() = runBlocking {
    val store = LocalStore(localDb(openDatabase()))
    val repo = PortfolioRepository(BankApi(bankClient(fakeBackend())), store)
    println("Saldo (red): ${repo.balance("ACC-00001234-82")}")
    println("Movimientos en caché: ${store.movements("ACC-00001234-82")}")
    repo.portfolio().forEach { println("  $it") }
    val close = Instant.parse("2026-11-02T20:59:00Z")
    println("${close} → día de mercado ${MarketCalendar.marketDay(close)}, abierto: ${MarketCalendar.isOpen(close)}, UTC${MarketCalendar.utcOffsetHours(close)}")
}
