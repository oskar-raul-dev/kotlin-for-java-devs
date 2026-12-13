package dev.raul.oskar.learning.kotlin.migration16

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Migration16Test {

    private val boot27 = File("boot27/src/main/kotlin/dev/raul/oskar/learning/kotlin/boot27")

    @Test
    fun `Jakarta EE packages migrate, JDK packages stay`() {
        assertEquals(Decision.MIGRATE, decide("javax.persistence.Entity"))
        assertEquals(Decision.MIGRATE, decide("javax.validation.constraints.NotBlank"))
        assertEquals(Decision.KEEP, decide("javax.crypto.Cipher"))
        assertEquals(Decision.KEEP, decide("javax.sql.DataSource"))
        assertEquals(Decision.UNKNOWN, decide("javax.money.MonetaryAmount"))
    }

    @Test
    fun `the longest prefix wins - transaction xa and annotation processing are JDK`() {
        assertEquals(Decision.MIGRATE, decide("javax.transaction.Transactional"))
        assertEquals(Decision.KEEP, decide("javax.transaction.xa.XAResource"))
        assertEquals(Decision.MIGRATE, decide("javax.annotation.PostConstruct"))
        assertEquals(Decision.KEEP, decide("javax.annotation.processing.Processor"))
    }

    @Test
    fun `a blind text replace would break javax crypto`() {
        val source = "import javax.crypto.Cipher\nimport javax.persistence.Entity\n"
        val blind = source.replace("javax.", "jakarta.")
        assertTrue("jakarta.crypto.Cipher" in blind)                  // no existe: no compilaría
        val smart = migrateImports(source).source
        assertTrue("import javax.crypto.Cipher" in smart)
        assertTrue("import jakarta.persistence.Entity" in smart)
    }

    @Test
    fun `rewriting boot27 properties leaves notes for what is not an import`() {
        val rewrite = migrateImports(File(boot27, "BankProperties.kt").readText())
        assertFalse("import javax." in rewrite.source)
        assertEquals(listOf("jakarta.validation.constraints.DecimalMin", "jakarta.validation.constraints.NotEmpty"),
            rewrite.changes.filter { it.decision == Decision.MIGRATE }.map { it.after })
        assertTrue(rewrite.notes.any { it.startsWith("@ConstructorBinding") })
    }

    @Test
    fun `the inventory of boot27 has only migrations and no unknowns`() {
        val inv = inventory(File("boot27/src/main/kotlin"))
        assertTrue(inv.getValue(Decision.MIGRATE).any { it.startsWith("javax.persistence") })
        assertTrue(inv.getValue(Decision.MIGRATE).any { it.startsWith("javax.validation") })
        assertFalse(Decision.UNKNOWN in inv)
    }

    @Test
    fun `the plan changes Spring, Kotlin and Hibernate in separate steps`() {
        assertEquals(listOf(5), stepsTouching("Hibernate 6"))
        assertEquals(listOf(4), stepsTouching("javax → jakarta"))
        assertEquals(listOf(3, 4), stepsTouching("jakarta"))         // el inventario busca las librerías sin versión jakarta
        assertEquals(6, PLAN.size)
    }
}
