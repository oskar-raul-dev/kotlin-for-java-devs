package dev.raul.oskar.learning.kotlin.shared

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

// kotlinx-datetime en lugar de java.time: LocalDate, LocalTime y TimeZone en todas las plataformas. El instante es
// kotlin.time.Instant (stdlib); kotlinx-datetime 0.7+ ya no tiene su propio Instant.

/** El Mercado opera en la hora de Nueva York (con horario de verano), de 9:30 a 16:00, de lunes a viernes. */
object MarketCalendar {
    val zone: TimeZone = TimeZone.of("America/New_York")
    private val open = LocalTime(9, 30)
    private val close = LocalTime(16, 0)

    /** El día de mercado de un instante: la fecha en Nueva York, no en UTC ni en el dispositivo. */
    fun marketDay(at: Instant): LocalDate = at.toLocalDateTime(zone).date

    fun isOpen(at: Instant): Boolean {
        val local = at.toLocalDateTime(zone)
        val weekday = local.dayOfWeek != DayOfWeek.SATURDAY && local.dayOfWeek != DayOfWeek.SUNDAY
        return weekday && local.time >= open && local.time < close
    }

    /** La diferencia con UTC en horas de un instante: −4 en verano, −5 en invierno. */
    fun utcOffsetHours(at: Instant): Int = zone.offsetAt(at).totalSeconds / 3600
}
