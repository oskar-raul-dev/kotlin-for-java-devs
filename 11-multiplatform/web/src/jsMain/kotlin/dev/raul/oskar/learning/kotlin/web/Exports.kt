@file:OptIn(ExperimentalJsExport::class)

package dev.raul.oskar.learning.kotlin.web

import dev.raul.oskar.learning.kotlin.kmp.Cents

// La API para JavaScript. En la frontera, Int y String: un Long de Kotlin no es un `number` de JS (ver la guía), y
// @JsExport no exporta todo (genéricos, `suspend`, la value class Cents). La API exportada se diseña aparte.

/** `commissionCents(10012, 50, 2000)` → 501 (centavos). */
@JsExport
fun commissionCents(priceCents: Int, quantity: Int, monthlyShares: Int): Int =
    commission(Cents(priceCents.toLong()), quantity.toLong(), monthlyShares.toLong()).value.toInt()

/** El tramo como texto, para mostrarlo: `"5 pb"`. */
@JsExport
fun tierLabel(monthlyShares: Int): String = "${commissionBps(monthlyShares.toLong())} pb"

/** `external`: una API de JavaScript declarada en Kotlin. `Intl.NumberFormat` formatea con la configuración del motor. */
external class Intl {
    class NumberFormat(locale: String, options: dynamic) {
        fun format(value: Double): String
    }
}

/** Formatear con Intl: lo que en la JVM sería NumberFormat. `dynamic` arma el objeto de opciones sin tipos. */
@JsExport
fun formatUsd(cents: Int): String {
    val options: dynamic = js("({})")
    options.style = "currency"
    options.currency = "USD"
    return Intl.NumberFormat("en-US", options).format(cents / 100.0)
}

/** `dynamic` apaga el compilador: un nombre mal escrito compila y falla (o da undefined) al correr. */
fun readDynamic(obj: dynamic, property: String): dynamic = obj[property]
