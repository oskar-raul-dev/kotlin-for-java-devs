package dev.raul.oskar.learning.kotlin.reflection

import java.time.Instant
import java.time.LocalDate
import kotlin.reflect.KClass
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.jvm.javaGetter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** Con `kotlin-reflect` en el classpath (lo que no funciona sin ella está en la suite `noReflectTest`). */
class ReflectionTest {

    private val day = LocalDate.of(2026, 10, 7)
    private val full = mapOf("id" to 1L, "description" to "Apertura", "bookedOn" to day, "memo" to "caja", "currency" to "EUR")

    @Test
    fun `the mapper fills the primary constructor by parameter name`() {
        assertEquals(JournalEntryRow(1, "Apertura", day, "caja", "EUR"), rowMapper<JournalEntryRow>().map(full))
    }

    @Test
    fun `a missing column with a default value uses the constructor default through callBy`() {
        val row = rowMapper<JournalEntryRow>().map(full - "currency")
        assertEquals("USD", row.currency)
    }

    @Test
    fun `a missing nullable column is null and a missing required one names the column`() {
        assertNull(rowMapper<JournalEntryRow>().map(full - "memo").memo)
        val error = assertFailsWith<IllegalArgumentException> { rowMapper<JournalEntryRow>().map(full - "bookedOn") }
        assertEquals("JournalEntryRow: falta la columna 'bookedOn'", error.message)
    }

    @Test
    fun `a value of the wrong type is rejected before calling the constructor`() {
        val error = assertFailsWith<IllegalArgumentException> { rowMapper<JournalEntryRow>().map(full + ("id" to "1")) }
        assertEquals("JournalEntryRow: la columna 'id' debía ser Long y llegó String", error.message)
        assertFailsWith<IllegalArgumentException> { rowMapper<JournalEntryRow>().map(full + ("description" to null)) }
    }

    @Test
    fun `the cached mapper keeps its metadata and agrees with the uncached one and with the hand-written one`() {
        val mapper = rowMapper<JournalEntryRow>()
        assertSame(mapper.parameters, mapper.parameters)                     // armada una vez
        for (row in ledgerRows(500)) {
            val expected = journalEntryByHand(row)
            assertEquals(expected, mapper.map(row))
            assertEquals(expected, mapRow(JournalEntryRow::class, row))
        }
    }

    @Test
    fun `the same mapper works for the market ticks`() {
        val at = Instant.parse("2026-10-07T14:30:00Z")
        val row = mapOf("symbol" to "KTLN", "priceCents" to 18_234L, "volume" to 300L, "at" to at)
        assertEquals(TickRow("KTLN", 18_234, 300, at), rowMapper<TickRow>().map(row))
    }

    @Test
    fun `KClass knows properties and nullability, Class only fields and getters`() {
        assertEquals(
            listOf("bookedOn: java.time.LocalDate", "currency: kotlin.String", "description: kotlin.String", "id: kotlin.Long", "memo: kotlin.String?"),
            kotlinView(JournalEntryRow::class),
        )
        val java = javaView(TickRow::class.java)
        assertTrue("field Companion" in java && "method getPriceCents" in java)   // el companion, como campo estático
        assertTrue(java.none { "notional" in it })                               // un fun no es propiedad para nadie
        assertEquals("getPriceCents", TickRow::priceCents.javaGetter!!.name)
    }

    @Test
    fun `typeOf keeps the generic arguments that a KClass erases`() {
        assertEquals("kotlin.collections.List<dev.raul.oskar.learning.kotlin.reflection.TickRow?>", fullType<List<TickRow?>>().toString())
        val erased: KClass<*> = listOf(1).let { it::class }
        assertTrue(erased.typeParameters.isNotEmpty() && erased.simpleName != "List<Int>")
    }

    @Test
    fun `callable references are reflection objects too`() {
        val tick = TickRow("KTLN", 200, 3, Instant.EPOCH)
        assertEquals(200L, TickRow::priceCents.get(tick))
        assertEquals(600L, TickRow::notionalCents.call(tick))
        assertEquals(listOf("symbol", "priceCents", "volume", "at"), TickRow::class.primaryConstructor!!.parameters.map { it.name })
        assertEquals(4, TickRow::class.memberProperties.size)
    }

    @Test
    fun `a class without a primary constructor cannot be mapped`() {
        val error = assertFailsWith<IllegalArgumentException> { RowMapper(CharSequence::class) }
        assertEquals("CharSequence no tiene constructor primario", error.message)
    }
}
