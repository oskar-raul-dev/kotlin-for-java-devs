package dev.raul.oskar.learning.kotlin.interop

import dev.raul.oskar.learning.kotlin.basics.Money
import dev.raul.oskar.learning.kotlin.exceptions.FxUnavailable
import dev.raul.oskar.learning.kotlin.exceptions.TransferService
import java.io.IOException
import java.io.PrintWriter
import java.io.StringWriter
import java.lang.reflect.Modifier
import java.math.BigDecimal
import java.nio.file.Path
import java.util.spi.ToolProvider
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InteropTest {
    private val table = LegacyRateTable()
    private val legacy = LegacyFxClient(mapOf("USD/EUR" to BigDecimal("0.92")))

    /** `javap -p` sobre una clase compilada, sin lanzar otro proceso. */
    private fun javap(type: Class<*>): String {
        val tool = ToolProvider.findFirst("javap").orElseThrow()
        val classes = Path.of(type.protectionDomain.codeSource.location.toURI()).toString()
        val out = StringWriter()
        val code = tool.run(PrintWriter(out), PrintWriter(out), "-p", "-cp", classes, type.name)
        assertEquals(0, code, out.toString())
        return out.toString().replace("dev.raul.oskar.learning.kotlin.", "")
    }

    @Test
    fun `a platform type travels unchecked until its first use`() {
        assertEquals("Euro", rawName(table, "EUR"))
        val name = rawName(table, "XXX")                       // String! con null adentro: nadie lo comprobó
        assertNull(name)
        assertFailsWith<NullPointerException> { rawName(table, "XXX").length }   // el NPE, lejos de la llamada a Java
    }

    @Test
    fun `declaring the type at the border checks it there`() {
        val e = assertFailsWith<NullPointerException> { requiredName(table, "XXX") }
        assertEquals("currencyName(...) must not be null", e.message)   // el chequeo que insertó Kotlin
        assertEquals("XXX", nameOrCode(table, "XXX"))
        val codes: MutableList<String> = table.codes()          // (Mutable)List<String!>!: también entra en una MutableList
        codes += "JPY"
        assertEquals(listOf("EUR", "GBP", "USD"), table.codes())   // era una copia nueva
    }

    @Test
    fun `jspecify nullable is a real nullable type`() {
        val rate: BigDecimal? = legacy.findRate("USD", "GBP")
        assertNull(rate)
        // legacy.findRate("USD", "GBP").scale()   // no compila: "only safe (?.) or non-null asserted (!!.) calls" (medido)
        // legacy.findRate(null, "EUR")            // no compila: "null cannot be a value of a non-null type 'String'" (@NullMarked)
        assertEquals(BigDecimal.ONE, legacy.rateOrOne("USD", "GBP"))
        assertEquals(BigDecimal("0.92"), legacy.rateOrOne("USD", "EUR"))
    }

    @Test
    fun `a checked exception from java passes through kotlin untouched`() {
        assertFailsWith<IOException> { legacy.fetchRate("EUR", "USD") }   // Kotlin no obligó a atraparla
        val service = TransferService(legacy.asFxRateClient(), mapOf("ACC-1" to Money.of("100.00"), "ACC-2" to Money.zero(Money.EUR)))
        service.transfer("k1", "ACC-1", "ACC-2", Money.of("10.00"))
        assertEquals(Money.of("9.20", Money.EUR), service.balanceOf("ACC-2"))
        val back = TransferService(legacy.asFxRateClient(), mapOf("ACC-2" to Money.of("5.00", Money.EUR), "ACC-1" to Money.zero()))
        val e = assertFailsWith<FxUnavailable> { back.transfer("k2", "ACC-2", "ACC-1", Money.of("1.00", Money.EUR)) }
        assertIs<IOException>(e.cause)                          // TransferService la tradujo sin perderla
        assertIs<IOException>(assertFailsWith<FxUnavailable> { legacy.strict().rate(Money.EUR, Money.USD) }.cause)
    }

    @Test
    fun `jvm annotations shape what java sees`() {
        val fees = javap(Fees::class.java)
        assertContains(fees, "public static final long BASIS_POINTS")                       // const val
        assertContains(fees, "public static final interop.Fees INSTANCE")
        assertContains(fees, "public static final basics.Money fee(basics.Money)")          // @JvmStatic
        assertContains(fees, "public final basics.Money feeWithoutStatic(basics.Money)")    // sin static: Fees.INSTANCE.…

        val rates = javap(Rates::class.java)
        assertContains(rates, "public static final interop.Rates EMPTY")                    // @JvmField en el companion
        assertContains(rates, "public static final interop.Rates of(java.util.Map<java.lang.String, ? extends java.math.BigDecimal>)")
        assertContains(rates, "public static final interop.Rates\$Companion Companion")
        assertFalse("parse" in rates)                                                       // solo en Rates.Companion
    }

    @Test
    fun `JvmOverloads generates constructors dropping from the end`() {
        val order = javap(TransferOrder::class.java)
        assertContains(order, "public final java.lang.String from;")                        // @JvmField: campo, sin getter
        assertFalse("getFrom" in order)
        // El de 7 parámetros (máscara de bits + marcador) es público pero sintético: Java no lo ve.
        val publicConstructors = TransferOrder::class.java.constructors.filter { !it.isSynthetic }.map { it.parameterCount }.sorted()
        assertEquals(listOf(3, 4, 5), publicConstructors)
        assertContains(order, "TransferOrder(java.lang.String, java.lang.String, basics.Money, java.lang.String, boolean, int, kotlin.jvm.internal.DefaultConstructorMarker)")
    }

    @Test
    fun `file JvmName and Throws are visible in the bytecode`() {
        val api = Class.forName("dev.raul.oskar.learning.kotlin.interop.BankApi")       // sin @file:JvmName sería ApiKt
        assertEquals(listOf(IOException::class.java), api.getMethod("readStatement", Path::class.java).exceptionTypes.toList())
        assertEquals(emptyList(), api.getMethod("readStatementUnchecked", Path::class.java).exceptionTypes.toList())
        assertTrue(Modifier.isStatic(api.getMethod("formatCents", Long::class.javaPrimitiveType).modifiers))
    }

    @Test
    fun `interface bodies are java default methods and JvmRecord is a record`() {
        assertTrue(FeePolicy::class.java.getMethod("fee", Money::class.java).isDefault)    // [2.2]: antes, DefaultImpls
        assertTrue(FxQuote::class.java.isRecord)
        assertEquals(listOf("pair", "rate"), FxQuote::class.java.recordComponents.map { it.name })
    }

    @Test
    fun `a read-only list is a mutable java list`() {
        val registry = AccountRegistry()
        registry.open("ACC-1")
        @Suppress("UNCHECKED_CAST")
        (registry.all as MutableList<String>).add("ACC-9")      // lo que hace Java sin cast: `registry.getAll().add(…)`
        assertEquals(listOf("ACC-1", "ACC-9"), registry.all)
        val snapshot = registry.snapshot as MutableList<String>
        snapshot.add("ACC-X")
        assertEquals(listOf("ACC-1", "ACC-9"), registry.all)    // la copia protege el estado
    }
}
