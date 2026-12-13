@file:OptIn(ExperimentalJsExport::class)

package dev.raul.oskar.learning.kotlin.web

import dev.raul.oskar.learning.kotlin.kmp.Cents

// La misma API para Wasm. Wasm es más estricto en la frontera: solo tipos que cruzan (números, String, Boolean,
// JsAny); no hay `dynamic`, y el código JS se escribe en funciones con `js("…")` como cuerpo.

@JsExport
fun commissionCents(priceCents: Int, quantity: Int, monthlyShares: Int): Int =
    commission(Cents(priceCents.toLong()), quantity.toLong(), monthlyShares.toLong()).value.toInt()

@JsExport
fun tierLabel(monthlyShares: Int): String = "${commissionBps(monthlyShares.toLong())} pb"

/** En Wasm, el puente a una API de JS: una función de nivel superior cuyo cuerpo es `js(...)`. */
private fun intlUsd(value: Double): String =
    js("new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(value)")

@JsExport
fun formatUsd(cents: Int): String = intlUsd(cents / 100.0)
