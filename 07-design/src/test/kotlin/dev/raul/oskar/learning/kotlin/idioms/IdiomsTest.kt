package dev.raul.oskar.learning.kotlin.idioms

import dev.raul.oskar.learning.kotlin.cases.Money
import java.nio.file.Path
import java.util.Optional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IdiomsTest {
    private val dir = Path.of("src/main/kotlin/dev/raul/oskar/learning/kotlin/idioms")

    @Test
    fun `an extension reads like a member and replaces a utility object`() {
        assertEquals(MoneyUtils.format(Money.of("12.50")), Money.of("12.50").format())
    }

    @Test
    fun `extensions are resolved by the declared type - they are not polymorphic`() {
        val declaredAsBase: BankAccount = SavingsAccount("ACC-00005678-39")
        assertEquals("cuenta", declaredAsBase.kind())                   // el objeto es un ahorro, pero el tipo dice cuenta
        assertEquals("ahorro", SavingsAccount("ACC-00005678-39").kind())
        assertEquals("ahorro ACC-00005678-39", declaredAsBase.describe()) // el miembro sí es virtual y gana a la extensión
    }

    @Test
    fun `a mutable list exposed as List changes under the reader`() {
        val leaky = LeakyWatchlist().apply { add("NVDA") }
        val seen = leaky.symbols
        leaky.add("AAPL")
        assertEquals(listOf("NVDA", "AAPL"), seen)                       // la "foto" cambió
        @Suppress("UNCHECKED_CAST")
        (leaky.symbols as MutableList<String>).clear()                   // y el que lee puede vaciarla con un cast
        assertEquals(emptyList(), leaky.symbols)

        val safe = Watchlist().apply { add("NVDA") }
        val photo = safe.symbols
        safe.add("AAPL")
        assertEquals(listOf("NVDA"), photo)
    }

    @Test
    fun `boolean flags allow impossible states and a sealed status does not`() {
        val flagged = FlaggedAccount("ACC-1").apply { frozen = true; closed = true }   // ¿congelada o cerrada?
        assertFalse(flagged.canDebit())
        assertTrue(AccountStatus.Open.canDebit())
        assertFalse(AccountStatus.Frozen("revisión").canDebit())
        assertFalse(AccountStatus.Closed.canDebit())
    }

    @Test
    fun `nullable types replace Optional`() {
        val balances = mapOf("ACC-1" to Money.of("10.00"))
        assertEquals(Optional.empty(), OptionalAccounts(balances).find("ACC-2"))
        assertNull(Accounts(balances).find("ACC-2"))
        assertEquals(Money.zero(), Accounts(balances).balanceOrZero("ACC-2"))
    }

    @Test
    fun `require blames the caller and check blames the state`() {
        assertFailsWith<IllegalArgumentException> { debit(Money.of("10.00"), Money.of("-1.00"), AccountStatus.Open) }
        assertFailsWith<IllegalStateException> { debit(Money.of("10.00"), Money.of("1.00"), AccountStatus.Closed) }
        assertEquals(Money.of("9.00"), debit(Money.of("10.00"), Money.of("1.00"), AccountStatus.Open))
        // La versión Java lanza RuntimeException en los dos casos: quien atrapa no distingue.
        val a = assertFailsWith<RuntimeException> { legacyDebit(Money.of("10.00"), Money.of("-1.00"), false) }
        val b = assertFailsWith<RuntimeException> { legacyDebit(Money.of("10.00"), Money.of("1.00"), true) }
        assertEquals(a::class, b::class)
    }

    @Test
    fun `named and default parameters replace a builder and init always validates`() {
        val request = TransferRequest(from = "ACC-1", to = "ACC-2", amount = Money.of("5.00"))
        assertEquals("", request.memo)
        assertEquals(request.copy(urgent = true).urgent, true)
        assertFailsWith<IllegalArgumentException> { request.copy(to = "ACC-1") }    // copy también pasa por init
    }

    @Test
    fun `the review counts what a Kotlin team flags in a PR`() {
        val javaStyle = review(dir.resolve("JavaStyle.kt"))
        val idiomatic = review(dir.resolve("Idiomatic.kt"))
        assertEquals(2, javaStyle[Smell.VAR])
        assertEquals(1, javaStyle[Smell.OPTIONAL])
        assertEquals(1, javaStyle[Smell.JAVA_UTILS])
        assertEquals(0, idiomatic.total)
    }

    @Test
    fun `the review ignores comments and strings`() {
        val code = """
            // un !! en un comentario
            /* var x = y!! */
            val message = "no uses !! ni var aquí"
            val total = values!!.sum()
            @Entity
            data class Account(val id: Long)
            class Book { val orders: MutableList<Long> = mutableListOf() }
        """.trimIndent()
        val report = review(code)
        assertEquals(1, report[Smell.BANG_BANG])
        assertEquals(0, report[Smell.VAR])
        assertEquals(1, report[Smell.DATA_CLASS_ENTITY])
        assertEquals(0, report[Smell.EXPOSED_MUTABLE])                    // en la misma línea que `class`: no lo ve
    }

    @Test
    fun `the legacy service is the baseline for the Saiyajin`() {
        // El ⚡ pide llegar a cero `!!` y a menos `var`: estos son los números de partida, medidos.
        val baseline = review(dir.resolve("LegacyTransferService.kt"))
        assertTrue(baseline[Smell.BANG_BANG] > 50, "medido: ${baseline[Smell.BANG_BANG]}")
        assertTrue(baseline[Smell.VAR] > 40, "medido: ${baseline[Smell.VAR]}")
        assertEquals(1, baseline[Smell.OPTIONAL])
    }

    @Test
    fun `the legacy service behaves as documented - including its quirks`() {
        val legacy = LegacyTransferService()
        assertEquals("OK", legacy.openAccount("ACC-00001234-82", "USD", "1000.00"))
        assertEquals("OK", legacy.openAccount("ACC-00005678-39", "EUR", "250"))
        assertEquals("ERROR:ID_FORMAT", legacy.openAccount("X-1", "USD", "1"))
        // 100 USD: débito 10000 + comisión 0,5 % (50) en USD; crédito 10000 / 1.08 = 9259 centavos de EUR (Double y round)
        assertEquals("OK:1:10050:9259", legacy.transfer("k-1", "ACC-00001234-82", "ACC-00005678-39", "100", "USD", "2026-10-07"))
        assertEquals("OK:1:10050:9259", legacy.transfer("k-1", "ACC-00001234-82", "ACC-00005678-39", "999", "USD", "2026-10-07"))   // idempotente por clave
        assertEquals("ERROR:DAY", legacy.transfer("k-2", "ACC-00001234-82", "ACC-00005678-39", "1", "USD", "2026-02-30"))
        assertEquals(1234L, LegacyTransferService.parseCents("12.345"))   // trunca, no redondea: así estaba
        assertEquals("899.50 USD", legacy.balance("ACC-00001234-82"))
    }
}
