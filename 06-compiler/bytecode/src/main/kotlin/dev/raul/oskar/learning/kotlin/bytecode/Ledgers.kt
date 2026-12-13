// Las funciones de nivel superior van a una clase estática con el nombre del archivo (`LedgersKt`); @file:JvmName la
// renombra. Va antes de `package`.
@file:JvmName("Ledgers")

package dev.raul.oskar.learning.kotlin.bytecode

/** Desde Java: `Ledgers.balanceAfter(1000L, 250L)` (sin la anotación sería `LedgersKt.balanceAfter`). */
fun balanceAfter(balanceCents: Long, debitCents: Long): Long = balanceCents - debitCents
