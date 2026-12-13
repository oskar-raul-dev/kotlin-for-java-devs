package dev.raul.oskar.learning.kotlin.kmp

import java.text.DecimalFormatSymbols
import java.util.Locale

actual fun platformName(): String = "Android"

/** Android también tiene java.text: mismo código que la JVM, otro `actual`. */
actual class NumberStyle actual constructor() {
    actual val decimalSeparator: Char = DecimalFormatSymbols.getInstance(Locale.getDefault()).decimalSeparator
}
