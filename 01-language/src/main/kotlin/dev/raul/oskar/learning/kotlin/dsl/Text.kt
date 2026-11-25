package dev.raul.oskar.learning.kotlin.dsl

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.oop.Position

/**
 * Los builders de la stdlib son DSLs pequeños: `buildString` y `buildList` [1.6] reciben una lambda con receptor
 * (`StringBuilder`, `MutableList`) y devuelven el valor terminado; el builder no sale del bloque.
 */
fun portfolioReport(positions: List<Position>): String = buildString {
    appendLine("%-6s %6s %10s %10s %10s".format("TICKER", "QTY", "COSTO", "ÚLTIMO", "P&L"))
    for (p in positions) {
        val last = p.lastPrice ?: p.averageCost
        val pnl = (last - p.averageCost) * p.quantity
        appendLine("%-6s %6d %10s %10s %10s".format(p.ticker, p.quantity, p.averageCost.amount, last.amount, pnl.amount))
    }
    append("TOTAL P&L ").append(totalPnl(positions))
}

fun totalPnl(positions: List<Position>): Money =
    positions.fold(Money.zero()) { acc, p -> acc + ((p.lastPrice ?: p.averageCost) - p.averageCost) * p.quantity }

/** Los tickers que perdieron, sin una `MutableList` a la vista: afuera queda una `List`. */
fun losers(positions: List<Position>): List<String> = buildList {
    for (p in positions) if ((p.lastPrice ?: p.averageCost) < p.averageCost) add(p.ticker)
    sort()
}

/**
 * Plantilla con varios `$` [2.2]: con `$$"""`, la interpolación pide `$$`, y un `$` suelto es texto. Sirve para JSON
 * con `"$type"` o `"$schema"` sin escribir `${'$'}` cada vez (lo que había que hacer antes de 2.2).
 */
fun positionsJson(positions: List<Position>): String =
    positions.joinToString(",\n", prefix = "[\n", postfix = "\n]") { p ->
        $$"""  {"$type": "position", "ticker": "$${p.ticker}", "quantity": $${p.quantity}}"""
    }
