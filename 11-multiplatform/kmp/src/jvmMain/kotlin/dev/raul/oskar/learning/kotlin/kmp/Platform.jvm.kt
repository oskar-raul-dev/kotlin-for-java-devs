package dev.raul.oskar.learning.kotlin.kmp

import java.text.DecimalFormatSymbols
import java.util.Locale

actual fun platformName(): String = "JVM"

/** En la JVM, el separador sale de java.text con el Locale por defecto (con `es_AR` sería la coma). */
actual class NumberStyle actual constructor() {
    actual val decimalSeparator: Char = DecimalFormatSymbols.getInstance(Locale.getDefault()).decimalSeparator
}
