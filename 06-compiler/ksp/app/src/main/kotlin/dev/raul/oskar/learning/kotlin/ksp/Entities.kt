package dev.raul.oskar.learning.kotlin.ksp

import java.time.Instant
import java.time.LocalDate

// Las entidades del curso con builder generado. Datos ficticios.

/** Una transferencia del Banco. `memo` es nullable: el builder generado lo deja en null si nadie lo asigna. */
@GenerateBuilder
data class Transfer(val from: String, val to: String, val amountCents: Long, val memo: String?)

/** Un tick del Mercado. */
@GenerateBuilder
data class Tick(val symbol: String, val priceCents: Long, val volume: Long, val at: Instant)

/** Un asiento del ledger, sin sus postings (los builders de colecciones son un ejercicio). */
@GenerateBuilder
data class JournalEntry(val id: Long, val description: String, val bookedOn: LocalDate)
