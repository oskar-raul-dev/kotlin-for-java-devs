package dev.raul.oskar.learning.kotlin.kotlin2

import dev.raul.oskar.learning.kotlin.json.Halt
import dev.raul.oskar.learning.kotlin.json.Quote
import dev.raul.oskar.learning.kotlin.json.Tick
import dev.raul.oskar.learning.kotlin.json.Trade
import dev.raul.oskar.learning.kotlin.oop.Side
import java.io.Serializable
import java.math.BigDecimal
import java.util.UUID
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid
import kotlin.uuid.toKotlinUuid

// Cada prueba lleva en el nombre la versión en que su construcción es estable (2_2 = 2.2; la JVM no admite puntos
// en un nombre de método). Las etiquetas salen de scripts/version-probes.sh.
class Kotlin2Test {
    private val ts = 1_793_000_000_000L            // 2026-10-26T07:33:20Z
    private val trade = Trade("ACME", ts, BigDecimal("101.25"), 1_500)
    private val quote = Quote("ORBX", ts, BigDecimal("50.00"), BigDecimal("50.05"))
    private val halt = Halt("LUMA", ts, "noticia pendiente")

    private fun clockAt(millis: Long) = object : Clock {
        override fun now() = Instant.fromEpochMilliseconds(millis)
    }

    @Test
    fun `2_2 a guard adds a condition to a when branch`() {
        assertEquals("bloque: 1500 ACME", describe(trade))
        assertEquals("trade: 999 ACME", describe(trade.copy(quantity = 999)))
        assertEquals("cotización de ORBX", describe(quote))
        assertEquals("cotización cruzada en ORBX", describe(quote.copy(bid = BigDecimal("50.06"))))
        assertEquals("suspensión de LUMA: noticia pendiente", describe(halt))
    }

    @Test
    fun `2_3 when is exhaustive after an early return`() {
        assertEquals(listOf("operación", "cotización", "sin lado"), listOf(trade, quote, halt).map(::side))
    }

    @Test
    fun `2_0 K2 smart casts that K1 rejected`() {
        assertEquals("ORBX", tickerOf(quote))           // supertipo común con ||
        assertNull(tickerOf("ACME"))
        assertEquals(BigDecimal("101.25"), priceOf(trade))   // desde un val booleano
        assertNull(priceOf(halt))
        assertEquals(4, lastTicker(listOf(halt)))       // variable asignada en una lambda inline
        assertEquals(0, lastTicker(emptyList()))
        val received = mutableListOf<String>()
        assertTrue(TradeFeed { received += it.ticker }.publish(trade))   // propiedad función sin ?.invoke()
        assertFalse(TradeFeed(null).publish(trade))
        assertEquals(listOf("ACME"), received)
    }

    @Test
    fun `2_4 Uuid keys an idempotent transfer`() {
        val registry = IdempotencyRegistry()
        val key = Uuid.parse("550e8400-e29b-41d4-a716-446655440000")
        assertEquals("ACC-1 -> ACC-2", registry.register(key, "ACC-1 -> ACC-2"))
        assertEquals("ACC-1 -> ACC-2", registry.register(key, "repetida"))    // la misma clave no registra otra
        assertEquals(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"), key.toJavaUuid())
        assertEquals(key, key.toJavaUuid().toKotlinUuid())
        assertEquals("550e8400e29b41d4a716446655440000", key.toHexString())
        assertTrue(registry.newKey() != registry.newKey())
    }

    @Test
    fun `2_3 Instant and Clock from the stdlib`() {
        val tick = Tick(1, "ACME", ts, BigDecimal("101.25"), 10, null, null)
        assertEquals(Instant.parse("2026-10-26T07:33:20Z"), tick.instant())
        assertEquals(java.time.Instant.ofEpochMilli(ts), tick.instant().toJavaInstant())
        assertFalse(tick.isStale(clockAt(ts + 60_000), 5.minutes))
        assertTrue(tick.isStale(clockAt(ts + 6 * 60_000), 5.minutes))
    }

    @Test
    fun `2_2 hex and Base64 in the stdlib`() {
        val (hex, base64) = statementDigest(listOf("ACC-1,100.00", "ACC-2,-100.00"))
        assertEquals(64, hex.length)                    // SHA-256: 32 bytes
        assertEquals(hex, Base64.decode(base64).toHexString())
        assertEquals("000000ff", 255.toHexString())
        assertEquals("QUNNRQ==", Base64.encode("ACME".encodeToByteArray()))
    }

    @Test
    fun `2_0 enumEntries works on a generic enum`() {
        assertEquals(Side.SELL, parseSide("sell"))
        assertNull(parseSide("hold"))
    }

    @Test
    fun `2_1 SubclassOptInRequired guards implementations only`() {
        assertEquals(BigDecimal("10.00"), applyAll(listOf(RoundToCents()), BigDecimal("10.005")))   // HALF_EVEN
        // class Raw : PostingRule { … } sin @OptIn(LedgerInternals::class) no compila (ver Exercises.md, 21).
    }

    @Test
    fun `2_4 explicit backing field and context parameter together`() {
        val log = EventLog()
        val book = QuoteBook()
        with(log) {
            book.add(quote)
            book.add(quote.copy(bid = BigDecimal("50.02")))
            assertFailsWith<IllegalArgumentException> { book.add(quote.copy(bid = BigDecimal("51.00"))) }
        }
        assertEquals(2, book.quotes.size)
        assertEquals(BigDecimal("50.02"), book.bestBid("ORBX")?.bid)
        assertEquals(listOf("ORBX 50.00/50.05", "ORBX 50.02/50.05"), log.lines)
    }

    @Test
    fun `2_0 lambdas use invokedynamic and changed their toString`() {
        assertContains(describeLambda(plainTask), "\$\$Lambda")        // K1 decía Function0<kotlin.Unit>
        assertFalse(plainTask is Serializable)
        assertIs<Serializable>(serializableTask)                       // @JvmSerializableLambda [1.8]: una clase
        assertFalse("\$\$Lambda" in describeLambda(serializableTask))
    }
}
