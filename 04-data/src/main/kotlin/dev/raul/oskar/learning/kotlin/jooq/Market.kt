package dev.raul.oskar.learning.kotlin.jooq

import dev.raul.oskar.learning.kotlin.jooq.generated.tables.references.TICK
import org.jooq.DSLContext
import org.jooq.impl.DSL.avg
import org.jooq.impl.DSL.cast
import org.jooq.impl.DSL.round
import org.jooq.impl.DSL.sum
import org.jooq.impl.SQLDataType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.random.Random

/** Un tick del Mercado (docs/Casos.md, caso B): precio con 4 decimales y cantidad negociada. */
data class TickRow(val symbol: String, val ts: LocalDateTime, val price: BigDecimal, val qty: Int)

/** El VWAP de un día: precio promedio ponderado por cantidad (sum(precio × cantidad) / sum(cantidad)). */
data class DailyVwap(val day: LocalDate, val vwap: BigDecimal)

/** La media móvil de un tick: el promedio de su precio y los `window - 1` anteriores (o menos al principio). */
data class MovingAverage(val ts: LocalDateTime, val price: BigDecimal, val average: BigDecimal)

/**
 * Ticks de un ticker en paseo aleatorio, con semilla fija (como `cases/Feed.kt` de 02-coroutines): `perDay` ticks por
 * día durante `days` días, desde un precio de referencia. Datos inventados.
 */
fun tickSeries(symbol: String, start: BigDecimal, days: Int, perDay: Int, seed: Long): List<TickRow> {
    val random = Random(seed)
    var price = start
    val first = LocalDate.of(2026, 10, 5).atTime(9, 30)
    return buildList {
        repeat(days) { d ->
            repeat(perDay) { i ->
                val stepBasisPoints = random.nextInt(-40, 41)                       // ±0,40 %
                price = (price + price * BigDecimal(stepBasisPoints).movePointLeft(4)).setScale(4, RoundingMode.HALF_EVEN)
                add(TickRow(symbol, first.plusDays(d.toLong()).plusMinutes(i * 7L), price, random.nextInt(1, 500)))
            }
        }
    }
}

/** Lo que jOOQ calcula **en la base**, con funciones de agregación y de ventana. */
class MarketAnalytics(private val ctx: DSLContext) {

    /** Lote: muchas filas en un INSERT. */
    fun insert(ticks: List<TickRow>): Int =
        ctx.insertInto(TICK, TICK.SYMBOL, TICK.TS, TICK.PRICE, TICK.QTY)
            .apply { ticks.forEach { values(it.symbol, it.ts, it.price, it.qty) } }
            .execute()

    /**
     * VWAP diario: `cast(ts as DATE)` agrupa por día (jOOQ lo escribe en cada dialecto) y `round(…, 4)` fija la escala
     * en la base: sin él, cada motor devuelve la división con otra cantidad de decimales.
     */
    fun dailyVwap(symbol: String): List<DailyVwap> {
        val day = cast(TICK.TS, SQLDataType.LOCALDATE)
        val vwap = round(sum(TICK.PRICE.times(TICK.QTY)).div(sum(TICK.QTY)), 4)
        return ctx.select(day, vwap).from(TICK)
            .where(TICK.SYMBOL.eq(symbol))
            .groupBy(day).orderBy(day)
            .fetch { (d, v) -> DailyVwap(d!!, v!!.setScale(4, RoundingMode.HALF_UP)) }
    }

    /**
     * Media móvil por tick con una función de ventana: `avg(price) over (order by ts rows between N preceding and
     * current row)`. El marco ROWS cuenta filas; RANGE contaría valores de `ts` (otra respuesta si hay empates).
     */
    fun movingAverage(symbol: String, window: Int): List<MovingAverage> {
        val average = round(avg(TICK.PRICE).over().orderBy(TICK.TS).rowsBetweenPreceding(window - 1).andCurrentRow(), 4)
        return ctx.select(TICK.TS, TICK.PRICE, average).from(TICK)
            .where(TICK.SYMBOL.eq(symbol))
            .orderBy(TICK.TS)
            .fetch { (ts, price, avg) -> MovingAverage(ts!!, price!!, avg!!.setScale(4, RoundingMode.HALF_UP)) }
    }
}

/** Las mismas cuentas en memoria, la referencia contra la que se comparan las consultas (redondeo HALF_UP, como SQL). */
object InMemoryMarket {
    fun dailyVwap(ticks: List<TickRow>): List<DailyVwap> =
        ticks.groupBy { it.ts.toLocalDate() }.toSortedMap().map { (day, list) ->
            val notional = list.fold(BigDecimal.ZERO) { acc, t -> acc + t.price * t.qty.toBigDecimal() }
            DailyVwap(day, notional.divide(list.sumOf { it.qty }.toBigDecimal(), 4, RoundingMode.HALF_UP))
        }

    fun movingAverage(ticks: List<TickRow>, window: Int): List<MovingAverage> =
        ticks.sortedBy { it.ts }.let { sorted ->
            sorted.mapIndexed { i, t ->
                val slice = sorted.subList(maxOf(0, i - window + 1), i + 1)
                val sum = slice.fold(BigDecimal.ZERO) { acc, s -> acc + s.price }
                MovingAverage(t.ts, t.price, sum.divide(slice.size.toBigDecimal(), 4, RoundingMode.HALF_UP))
            }
        }
}
