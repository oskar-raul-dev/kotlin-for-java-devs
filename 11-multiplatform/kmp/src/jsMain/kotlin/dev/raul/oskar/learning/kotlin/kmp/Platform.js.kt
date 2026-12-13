package dev.raul.oskar.learning.kotlin.kmp

actual fun platformName(): String = "JS"

/** En JS se le pregunta al motor: `Intl.NumberFormat` con `dynamic`, sin comprobación de tipos. */
actual class NumberStyle actual constructor() {
    actual val decimalSeparator: Char =
        (js("(1.5).toLocaleString()") as String).firstOrNull { !it.isDigit() } ?: '.'
}
