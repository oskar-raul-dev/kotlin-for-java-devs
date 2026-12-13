package dev.raul.oskar.learning.kotlin.migration14

import dev.raul.oskar.learning.kotlin.cases.REFERENCE_PRICES
import dev.raul.oskar.learning.kotlin.language14.Cents
import dev.raul.oskar.learning.kotlin.language14.QuoteResult
import dev.raul.oskar.learning.kotlin.language14.bestAndWorst
import dev.raul.oskar.learning.kotlin.language14.checksum
import dev.raul.oskar.learning.kotlin.language14.displayName
import dev.raul.oskar.learning.kotlin.language14.normalizeTicker
import dev.raul.oskar.learning.kotlin.language14.quoteLines
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** La versión portable se comporta igual que la original: es la red de seguridad de cada salto. */
class Migration14Test {

    private val inputs = listOf(" acme ", "nUbE", "", "  ", "kapa", "luma")

    @Test
    fun `portable string functions match the 1_4 originals`() {
        for (raw in inputs) {
            assertEquals(normalizeTicker(raw), portableNormalizeTicker(raw), "normalize '$raw'")
            assertEquals(displayName(raw), portableDisplayName(raw), "displayName '$raw'")
        }
    }

    @Test
    fun `per-character upper case differs from String upper case on a sharp s`() {
        // String.toUpperCase aplica las reglas de Unicode para cadenas: "ß" → "SS" (cambia la longitud).
        // Character.toUpperCase trabaja carácter por carácter y no puede devolver dos: deja "ß".
        assertEquals("STRASSE", normalizeTicker("straße"))
        assertEquals("STRAßE", portableNormalizeTicker("straße"))
    }

    @Test
    fun `portable checksum matches without toInt or code`() {
        for (ticker in REFERENCE_PRICES.keys) assertEquals(checksum(ticker), portableChecksum(ticker), ticker)
    }

    @Test
    fun `portable best and table match the originals`() {
        val found = REFERENCE_PRICES.map { (t, p) -> QuoteResult.Found(t, Cents(p.movePointRight(2).longValueExact())) }
        val portable = REFERENCE_PRICES.mapValues { PortableCents(it.value.movePointRight(2).longValueExact()) }
        assertEquals(bestAndWorst(found)!!.first.ticker, portableBest(portable))
        assertEquals(quoteLines(found), portableQuoteLines(portable.toList()))
    }

    @Test
    fun `versions compare by number, not as text`() {
        assertTrue(compareVersions("1.10", "1.9") > 0)
        assertEquals(0, compareVersions("2.4", "2.4.0"))
    }

    @Test
    fun `the jump from 1_4 to 1_6 brings the stdlib deprecations and the when warning`() {
        val found = breakagesBetween("1.4", "1.6").map { it.since to it.construct }
        assertTrue("1.5" to "toUpperCase()/toLowerCase()" in found)
        assertTrue("1.6" to "when no exhaustivo como sentencia sobre sealed/enum" in found)
        assertTrue(found.none { it.first == "1.7" })
    }

    @Test
    fun `two measured errors must be fixed before compiling in 2_4`() {
        assertEquals(
            setOf("when no exhaustivo como sentencia sobre sealed/enum", "toUpperCase()/toLowerCase()"),
            errorsAt("2.4").map { it.construct }.toSet(),
        )
        assertTrue(errorsAt("1.6").isEmpty())                // hasta 1.6, todo compila (con avisos)
    }
}
