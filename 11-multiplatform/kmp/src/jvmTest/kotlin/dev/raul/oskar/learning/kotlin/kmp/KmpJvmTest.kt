package dev.raul.oskar.learning.kotlin.kmp

import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

/** jvmTest ve lo de la JVM (java.*): aquí sí se puede comparar con BigDecimal, la representación de la base. */
class KmpJvmTest {

    @Test
    fun `cents agree with BigDecimal half-even on the JVM`() {
        for (amount in listOf(250L, 350L, 12_345L, -12_345L, 100_001L)) {
            for (bps in listOf(1, 5, 10, 100)) {
                val expected = BigDecimal.valueOf(amount).multiply(BigDecimal(bps)).divide(BigDecimal(10_000), 0, java.math.RoundingMode.HALF_EVEN).toLong()
                assertEquals(expected, Cents(amount).basisPoints(bps).value, "$amount × $bps pb")
            }
        }
    }

    @Test
    fun `the JVM actual follows the default locale`() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("es-AR"))
            assertEquals(',', NumberStyle().decimalSeparator)
            assertEquals(',', DecimalFormatSymbols.getInstance().decimalSeparator)
        } finally {
            Locale.setDefault(previous)
        }
    }
}
