package dev.raul.oskar.learning.kotlin.sqldelight

import dev.raul.oskar.learning.kotlin.jdbc.AccountRow
import dev.raul.oskar.learning.kotlin.jdbc.MovementRow
import dev.raul.oskar.learning.kotlin.jdbc.money

/** `./gradlew -p 04-data run -Plesson=sqldelight`: SQLite en memoria, sin Docker. */
fun main() {
    inMemoryDriver().use { driver ->
        val db = localDb(driver)
        val ledger = LocalLedger(db)
        val bea = "ACC-00005678-39"
        ledger.cache(AccountRow("ACC-00001234-82", "USD", money("994.00")))
        ledger.cache(AccountRow(bea, "USD", money("256.00")))
        val movements = (1..3).map { MovementRow(it.toLong(), "Pago $it", 'D', money("$it.00")) }
        ledger.saveMovements(bea, movements)
        ledger.saveMovements(bea, movements)                       // repetir la sincronización no duplica
        println("Cuentas: ${ledger.accounts()}")
        println("Totales por moneda: ${ledger.totals()}")
        println("Movimientos de $bea (${ledger.movementCount()} filas): ${ledger.movements(bea)}")
        println("Página después del asiento 1: ${ledger.page(bea, afterEntryId = 1, limit = 1)}")

        val watchlist = LocalWatchlist(db)
        listOf("NVDA", "AAPL", "MSFT").forEach { watchlist.add(it) }
        watchlist.setAlert("NVDA", money("150.00"))
        println("Lista de seguimiento: ${watchlist.all()}")
    }
}
