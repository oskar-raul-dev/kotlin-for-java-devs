package dev.raul.oskar.learning.kotlin.quality

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QualityTest {
    private val detekt = """
        <?xml version="1.0" encoding="UTF-8"?>
        <checkstyle version="4.3">
        <file name="/repo/src/main/kotlin/demo/Fees.kt">
            <error line="7" column="40" severity="warning" message="magic" source="detekt.MagicNumber" />
            <error line="9" column="12" severity="warning" message="bang" source="detekt.UnsafeCallOnNullableType" />
        </file>
        <file name="/repo/src/main/kotlin/demo/Rates.kt">
            <error line="3" column="5" severity="warning" message="magic" source="detekt.MagicNumber" />
        </file>
        </checkstyle>
    """.trimIndent()

    private val kover = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <!DOCTYPE report PUBLIC "-//JACOCO//DTD Report 1.1//EN" "report.dtd">
        <report name="demo">
            <package name="demo">
                <counter type="LINE" missed="9" covered="1"/>
            </package>
            <counter type="INSTRUCTION" missed="10" covered="30"/>
            <counter type="LINE" missed="2" covered="8"/>
        </report>
    """.trimIndent()

    @Test
    fun `detekt findings come from the checkstyle report`() {
        val findings = parseDetekt(detekt)
        assertEquals(Finding("MagicNumber", "Fees.kt", 7), findings.first())
        assertEquals(3, findings.size)
    }

    @Test
    fun `rules are ranked by how often they appear`() {
        assertEquals(listOf("MagicNumber" to 2, "UnsafeCallOnNullableType" to 1), byRule(parseDetekt(detekt)))
    }

    @Test
    fun `only the report totals count, not the package counters`() {
        val coverage = parseKover(kover)
        assertEquals(listOf("INSTRUCTION", "LINE"), coverage.map { it.counter })
        assertEquals(80.0, coverage.single { it.counter == "LINE" }.percent)
    }

    @Test
    fun `the bound is inclusive like Kover minBound`() {
        val coverage = parseKover(kover)
        assertTrue(meetsBound(coverage, 80))
        assertFalse(meetsBound(coverage, 81))
        assertFalse(meetsBound(emptyList(), 1))
        assertEquals(100.0, Coverage("BRANCH", 0, 0).percent)
    }
}
