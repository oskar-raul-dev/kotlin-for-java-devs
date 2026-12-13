package dev.raul.oskar.learning.kotlin.gof

import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Side
import java.math.BigDecimal

// Builder, Factory method, Singleton y Template method, y lo que el lenguaje ya trae para cada uno.

/** Builder → parámetros con nombre y por defecto; la validación va en `init` (gof/java/OrderTicketJava.java es el Builder). */
data class OrderTicket(
    val symbol: String,
    val side: Side,
    val quantity: Long,
    val limit: Money? = null,
    val timeInForce: String = "DAY",
) {
    init {
        require(symbol.isNotBlank()) { "falta el ticker" }
        require(quantity > 0) { "cantidad debe ser positiva: $quantity" }
    }
}

/**
 * Factory method → `companion object { fun of(…) }`: el nombre dice que puede normalizar o devolver una instancia ya
 * creada. `operator fun invoke` hace lo mismo con cara de constructor: `Ticker("nvda")` devuelve una instancia
 * cacheada, cosa que un constructor nunca hace, y eso confunde al que lee.
 */
class Ticker private constructor(val symbol: String) {
    override fun toString() = symbol

    companion object {
        private val cache = mutableMapOf<String, Ticker>()
        fun of(raw: String): Ticker = cache.getOrPut(raw.trim().uppercase()) { Ticker(raw.trim().uppercase()) }
        operator fun invoke(raw: String): Ticker = of(raw)
    }
}

/**
 * Singleton → `object`: seguro entre hilos y perezoso, pero es estado global. Quien lo usa directo no se puede probar
 * con otra tasa (gof/java/FeeScheduleJava.java es el `getInstance()` de siempre).
 */
object FeeSchedule {
    var ratePercent: BigDecimal = BigDecimal("0.5")
}

/** Usa el singleton directo: la prueba tiene que cambiar el estado global (y restaurarlo). */
fun feeWithGlobalSchedule(notional: Money): Money = notional.percent(FeeSchedule.ratePercent)

/** La alternativa: la tasa entra como dependencia; el `object` queda como valor por defecto en el borde. */
fun feeWith(notional: Money, ratePercent: () -> BigDecimal = { FeeSchedule.ratePercent }): Money = notional.percent(ratePercent())

/**
 * Template method → función de orden superior: el algoritmo fijo (abrir, auditar, cerrar) y el "hueco" como lambda.
 * En Java sería una clase abstracta con un método `protected abstract` que cada subclase rellena.
 */
inline fun <T> audited(operation: String, log: MutableList<String>, step: () -> T): T {
    log += "BEGIN $operation"
    return try {
        step().also { log += "OK $operation" }
    } catch (e: Exception) {
        log += "FAIL $operation: ${e.message}"
        throw e
    }
}
