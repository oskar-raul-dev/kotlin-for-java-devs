package dev.raul.oskar.learning.kotlin.cases

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Copia mínima del `Money` de `01-language/basics` (docs/Casos.md): aquí solo hace falta un monto con escala 2 y
 * redondeo HALF_EVEN. Cada sección es un proyecto independiente, así que `25-interview` trae su propia versión.
 */
fun money(text: String): BigDecimal = BigDecimal(text).setScale(2, RoundingMode.HALF_EVEN)

/** Centavos ↔ monto: en una pizarra, sumar centavos en `Long` evita pelear con la escala de `BigDecimal`. */
fun BigDecimal.toCents(): Long = setScale(2, RoundingMode.HALF_EVEN).movePointRight(2).longValueExact()

fun Long.fromCents(): BigDecimal = BigDecimal.valueOf(this, 2)
