package dev.raul.oskar.learning.kotlin.kmp

import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Preferir interfaces a `expect class`: el reloj se inyecta y en las pruebas es fijo. `kotlin.time.Clock.System`
 * (stdlib 2.3) ya funciona en todas las plataformas.
 */
fun interface TimeSource {
    fun now(): Instant
}

val systemTime = TimeSource { Clock.System.now() }

/** El tablero del portafolio: lo que muestran `composemp` y `12-android`. */
data class PortfolioRow(val symbol: String, val quantity: Long, val last: Cents, val marketValue: Cents, val pnl: Cents)

fun portfolioRows(positions: List<Position>, last: Map<String, Cents>): List<PortfolioRow> =
    positions.map { p ->
        val price = last[p.symbol] ?: p.averageCost
        PortfolioRow(p.symbol, p.quantity, price, p.marketValue(price), p.unrealizedPnl(price))
    }.sortedByDescending { it.marketValue }

/** Un número con un decimal, tal como lo convierte cada plataforma: la JVM escribe `1.0` y JS escribe `1`. */
fun describe(value: Double): String = value.toString()
