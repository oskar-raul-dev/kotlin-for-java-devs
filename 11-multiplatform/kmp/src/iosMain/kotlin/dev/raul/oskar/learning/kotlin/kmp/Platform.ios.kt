package dev.raul.oskar.learning.kotlin.kmp

import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.decimalSeparator

actual fun platformName(): String = "iOS"

/** En iOS, Foundation: Kotlin/Native llama a las APIs de Objective-C directamente (`platform.Foundation`). */
actual class NumberStyle actual constructor() {
    actual val decimalSeparator: Char = NSLocale.currentLocale.decimalSeparator.firstOrNull() ?: '.'
}
