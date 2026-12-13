package dev.raul.oskar.learning.kotlin.reflection

import java.time.Instant
import java.time.LocalDate

// Las filas del caso: lo que devolvería una consulta (Map<String, Any?> por fila) convertido a data class. Datos ficticios.

/** Un asiento del ledger. `memo` es nullable; `currency` tiene valor por defecto (`callBy` lo respeta). */
data class JournalEntryRow(
    val id: Long,
    val description: String,
    val bookedOn: LocalDate,
    val memo: String? = null,
    val currency: String = "USD",
)

/** Un tick del Mercado. */
data class TickRow(val symbol: String, val priceCents: Long, val volume: Long, val at: Instant) {
    fun notionalCents(): Long = priceCents * volume

    companion object {
        const val SOURCE = "feed-demo"
    }
}

/** El mapper escrito a mano: lo que la reflexión ahorra escribir y contra lo que se mide. */
fun journalEntryByHand(row: Map<String, Any?>): JournalEntryRow = JournalEntryRow(
    id = row["id"] as Long,
    description = row["description"] as String,
    bookedOn = row["bookedOn"] as LocalDate,
    memo = row["memo"] as String?,
    currency = row["currency"] as String? ?: "USD",
)
