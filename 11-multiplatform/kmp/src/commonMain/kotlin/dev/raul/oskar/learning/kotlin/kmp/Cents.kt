package dev.raul.oskar.learning.kotlin.kmp

import kotlin.jvm.JvmInline

// El Money de 01-language usa java.math.BigDecimal: no existe en commonMain. El dominio común guarda los montos en
// centavos (Long) dentro de una value class: exacto, sin dependencias y igual en JVM, iOS, JS y Wasm.

/** Un monto en centavos. `Cents(12345)` es 123.45. */
@JvmInline
value class Cents(val value: Long) : Comparable<Cents> {
    operator fun plus(other: Cents) = Cents(value + other.value)
    operator fun minus(other: Cents) = Cents(value - other.value)
    operator fun times(quantity: Long) = Cents(value * quantity)
    operator fun unaryMinus() = Cents(-value)
    override fun compareTo(other: Cents) = value.compareTo(other.value)

    /**
     * Una tasa en puntos básicos (1 pb = 0,01 %), redondeada al centavo con HALF_EVEN, como el `Money` de la base.
     * `Cents(100_000).basisPoints(5)` es 0,05 % de 1000.00 = 0.50.
     */
    fun basisPoints(bps: Int): Cents {
        val scaled = value * bps                     // en centésimas de centavo… por cada 10 000
        val quotient = scaled / 10_000
        val remainder = scaled % 10_000
        val twice = kotlin.math.abs(remainder) * 2
        val roundUp = twice > 10_000 || (twice == 10_000L && quotient % 2 != 0L)
        val sign = if (scaled < 0) -1 else 1
        return Cents(if (roundUp) quotient + sign else quotient)
    }

    /** `123.45`, `-0.05`: sin `String.format` (no existe en commonMain). */
    override fun toString(): String {
        val abs = kotlin.math.abs(value)
        val text = "${abs / 100}.${(abs % 100).toString().padStart(2, '0')}"
        return if (value < 0) "-$text" else text
    }

    companion object {
        val ZERO = Cents(0)

        /** Acepta `12`, `12.3` y `12.34`; rechaza más de dos decimales en vez de redondear en silencio. */
        fun parse(text: String): Cents {
            val match = requireNotNull(Regex("""(-?)(\d+)(?:\.(\d{1,2}))?""").matchEntire(text.trim())) { "monto inválido: '$text'" }
            val (sign, whole, fraction) = match.destructured
            val cents = whole.toLong() * 100 + fraction.padEnd(2, '0').ifEmpty { "0" }.toLong()
            return Cents(if (sign == "-") -cents else cents)
        }
    }
}
