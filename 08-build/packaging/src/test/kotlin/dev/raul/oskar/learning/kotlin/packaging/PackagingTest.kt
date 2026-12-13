package dev.raul.oskar.learning.kotlin.packaging

import kotlinx.serialization.json.Json
import java.io.File
import java.math.BigDecimal
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** La lógica del conciliador y una prueba de humo de cada paquete (los construye Gradle antes de esta prueba). */
class PackagingTest {
    private val expected = "emparejadas: 4"
    private val day = LocalDate.of(2026, 10, 5)

    private fun artifact(name: String) = File(System.getProperty("packaging.$name"))

    private fun run(vararg command: String): String {
        val process = ProcessBuilder(*command).redirectErrorStream(true).start()
        check(process.waitFor(1, TimeUnit.MINUTES)) { "no terminó: ${command.toList()}" }
        return process.inputStream.bufferedReader().readText().also {
            assertEquals(0, process.exitValue(), it)
        }
    }

    private val java = File(System.getProperty("java.home"), "bin/java").absolutePath

    @Test
    fun `quoted csv fields keep their commas`() {
        assertEquals(
            listOf("2026-10-02", "PAGO TARJETA, LIBRERÍA NORTE", "-154.30", "BNK-70002"),
            splitCsv("2026-10-02,\"PAGO TARJETA, LIBRERÍA NORTE\",-154.30,BNK-70002"),
        )
    }

    @Test
    fun `lines match by amount within the date tolerance, the closest first`() {
        val bank = listOf(StatementLine(day, "PAGO", BigDecimal("-10.00"), "B1"))
        val ledger = listOf(
            LedgerLine("J-far", day.plusDays(2), "Pago", BigDecimal("-10.0")),
            LedgerLine("J-near", day.minusDays(1), "Pago", BigDecimal("-10.00")),
            LedgerLine("J-late", day.plusDays(3), "Pago", BigDecimal("-10.00")),
        )
        val result = reconcile(bank, ledger)
        assertEquals(listOf("B1" to "J-near"), result.matched)
        assertEquals(listOf("J-far", "J-late"), result.onlyInLedger)
        assertEquals("20.00", result.difference)
    }

    @Test
    fun `the bundled sample reconciles with one line left on each side`() {
        val result = reconcile(
            parseStatement(File("src/main/resources/sample/statement.csv").readText()),
            parseLedger(File("src/main/resources/sample/ledger.csv").readText()),
        )
        assertEquals(4, result.matched.size)
        assertEquals(listOf("BNK-70004"), result.onlyInStatement)
        assertEquals(listOf("JE-000005"), result.onlyInLedger)
        val json = Json.encodeToString(Reconciliation.serializer(), result)
        assertEquals(result, Json.decodeFromString(Reconciliation.serializer(), json))
    }

    @Test
    fun `the fat jar runs alone with java -jar`() {
        assertContains(run(java, "-jar", artifact("fatJar").path), expected)
    }

    @Test
    fun `the fat jar merges META-INF services only when told to`() {
        fun drivers(jar: File) = ZipFile(jar).use { zip ->
            zip.getInputStream(zip.getEntry("META-INF/services/java.sql.Driver")).bufferedReader().readLines()
        }
        assertEquals(listOf("org.h2.Driver", "org.postgresql.Driver"), drivers(artifact("fatJar")))
        // Sin fusionar, gana el primero: el ServiceLoader ya no encuentra el driver de PostgreSQL.
        assertEquals(listOf("org.h2.Driver"), drivers(artifact("noMergeJar")))
    }

    @Test
    fun `the application distribution has a start script and its jars`() {
        val dist = artifact("dist")
        assertTrue(dist.resolve("lib").listFiles()!!.any { it.name.startsWith("kotlin-stdlib") })
        assertContains(run(dist.resolve("bin/reconcile").path, "--json"), "\"onlyInLedger\":[\"JE-000005\"]")
    }

    @Test
    fun `the jlink image brings its own runtime with only java base`() {
        val image = artifact("jlink")
        assertContains(run(image.resolve("bin/reconcile").path), expected)
        val modules = run(image.resolve("runtime/bin/java").path, "--list-modules")
        assertEquals(listOf("java.base"), modules.lines().filter { it.isNotBlank() }.map { it.substringBefore('@') })
    }

    @Test
    fun `sizes of each package`() {
        val fat = artifact("fatJar").length()
        val runtime = artifact("jlink").resolve("runtime").walkTopDown().filter { it.isFile }.sumOf { it.length() }
        println("fat jar: ${fat / KIB} KiB · runtime de jlink: ${runtime / KIB / KIB} MiB")
        assertTrue(fat < runtime, "el fat jar no trae JVM; la imagen de jlink sí")
    }

    private companion object {
        const val KIB = 1024
    }
}
