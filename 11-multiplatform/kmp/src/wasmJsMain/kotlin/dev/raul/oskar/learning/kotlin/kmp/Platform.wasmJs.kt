package dev.raul.oskar.learning.kotlin.kmp

actual fun platformName(): String = "Wasm"

private fun localeNumber(): String = js("(1.5).toLocaleString()")

/** En Wasm, el puente a JS es una función con `js(...)` como cuerpo: solo tipos que cruzan la frontera (String). */
actual class NumberStyle actual constructor() {
    actual val decimalSeparator: Char = localeNumber().firstOrNull { !it.isDigit() } ?: '.'
}
