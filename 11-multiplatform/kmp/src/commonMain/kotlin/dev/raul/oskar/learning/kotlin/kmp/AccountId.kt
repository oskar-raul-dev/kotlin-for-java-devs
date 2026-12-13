package dev.raul.oskar.learning.kotlin.kmp

import kotlin.jvm.JvmInline

/**
 * Un número de cuenta del Banco: `ACC-` + 8 dígitos + 2 de control, como en el IBAN:
 * `control = 98 − (número × 100 mod 97)` (docs/Casos.md). El constructor es privado: solo se llega por [parse].
 */
@JvmInline
value class AccountId private constructor(val value: String) {
    override fun toString() = value

    companion object {
        private val FORMAT = Regex("""ACC-(\d{8})-(\d{2})""")

        fun control(number: Long): Int = (98 - (number * 100 % 97)).toInt()

        /** `null` si el formato o el control no cuadran. */
        fun parse(raw: String): AccountId? {
            val match = FORMAT.matchEntire(raw.trim()) ?: return null
            val (number, check) = match.destructured
            return if (control(number.toLong()) == check.toInt()) AccountId(raw.trim()) else null
        }

        fun of(number: Long): AccountId = AccountId("ACC-${number.toString().padStart(8, '0')}-${control(number).toString().padStart(2, '0')}")
    }
}
