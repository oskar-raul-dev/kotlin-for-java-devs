package dev.raul.oskar.learning.kotlin.assertions

import assertk.all
import assertk.assertAll
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.prop
import dev.raul.oskar.learning.kotlin.cases.Account
import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Tick
import dev.raul.oskar.learning.kotlin.cases.candles
import io.kotest.assertions.assertSoftly
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Los mensajes de cada estilo, comprobados: cada aserción falla a propósito dentro de `messageOf` y la prueba mira qué
 * dijo. Mensajes medidos con kotlin.test 2.4.21, Kotest 6.2.7, AssertK 0.28.1 y power-assert 2.4.21.
 */
class AssertionsTest {

    @Test
    fun `kotlin test says expected and actual and nothing else`() {
        // Medido: kotlin.test delega en el Asserter que encuentra. En las pruebas es el de JUnit 5 (kotlin-test-junit5)
        // y el mensaje es el de JUnit; en `run -Plesson=assertions` no hay JUnit y sale "Expected <…>, actual <…>.".
        assertEquals("expected: <92.00 EUR> but was: <91.99 EUR>", messageOf(FailingChecks::kotlinTestCredit))
    }

    @Test
    fun `swapping expected and actual gives the message backwards`() {
        val swapped = messageOf { assertEquals(FailingChecks.receipt.credited, FailingChecks.expectedCredit) }
        assertEquals("expected: <91.99 EUR> but was: <92.00 EUR>", swapped)   // lee como si el esperado fuera 91.99
    }

    @Test
    fun `kotest diffs data classes field by field`() {
        val message = messageOf(FailingChecks::kotestCredit)
        assertTrue("└ amount: expected:<92.00> but was:<91.99>" in message)
        val candles = messageOf(FailingChecks::kotestCandles)
        assertTrue("low expected: 98.00 USD" in candles)                    // encuentra el campo que difiere
    }

    @Test
    fun `assertk names the property and marks the differing characters`() {
        val message = messageOf(FailingChecks::assertkCredit)
        assertTrue(message.startsWith("expected [credited]:<9[2.00] EUR> but was:<9[1.99] EUR>"))
        assertTrue("at index:0" in messageOf(FailingChecks::assertkCandles))
    }

    @Test
    fun `power-assert draws every subexpression of the configured call`() {
        val message = messageOf(FailingChecks::powerAssertCredit)
        assertTrue("assertTrue(receipt.credited == expectedCredit)" in message)
        assertTrue("91.99 EUR" in message && "92.00 EUR" in message && "false" in message)
        assertTrue("98.50 USD" in messageOf(FailingChecks::powerAssertCandles))
    }

    @Test
    fun `power-assert only rewrites the functions it was given - check stays plain`() {
        val credited = FailingChecks.receipt.credited
        val plain = runCatching { check(credited == FailingChecks.expectedCredit) }.exceptionOrNull()!!.message
        assertEquals("Check failed.", plain)
        // kotlin.assert sí está configurada (y corre porque Gradle pone -ea en las pruebas).
        assertTrue("credited == FailingChecks.expectedCredit" in messageOf { assert(credited == FailingChecks.expectedCredit) })
    }

    @Test
    fun `assertNotNull of kotlin test smart casts and assertk isNotNull returns a non-null assert`() {
        val accounts = mapOf("ACC-00001234-82" to Account("ACC-00001234-82", Money.USD, Money.of("10.00")))
        val found: Account? = accounts["ACC-00001234-82"]
        assertNotNull(found)
        assertEquals(Money.of("10.00"), found.balance)               // sin !!: el contrato de assertNotNull hace smart cast
        assertThat(found).isNotNull().prop(Account::balance).isEqualTo(Money.of("10.00"))
    }

    @Test
    fun `soft assertions report every failure together`() {
        val receipt = FailingChecks.receipt
        val kotest = messageOf {
            assertSoftly {
                receipt.credited shouldBe FailingChecks.expectedCredit
                receipt.id shouldBe "TRF-000002"
            }
        }
        assertTrue("The following 2 assertions failed" in kotest, kotest)
        val assertk = messageOf {
            assertAll {
                assertThat(receipt.credited).isEqualTo(FailingChecks.expectedCredit)
                assertThat(receipt.id).isEqualTo("TRF-000002")
            }
        }
        assertTrue("The following assertions failed (2 failures)" in assertk, assertk)
        assertThat(receipt).all { prop("debited") { it.debited }.isEqualTo(Money.of("100.00")) }
    }

    @Test
    fun `BigDecimal equality trips on scale and doubles need a tolerance`() {
        assertEquals("expected: <92.0> but was: <92.00>", messageOf { assertEquals(BigDecimal("92.0"), BigDecimal("92.00")) })
        assertEquals(0, BigDecimal("92.0").compareTo(BigDecimal("92.00")))
        assertEquals(Money.of("92.0", Money.EUR), Money.of("92.00", Money.EUR))   // Money normaliza la escala
        assertTrue(0.1 + 0.2 != 0.3)
        assertEquals(0.3, 0.1 + 0.2, absoluteTolerance = 1e-9)
        0.1 + 0.2 shouldBe (0.3 plusOrMinus 1e-9)
    }

    @Test
    fun `a not-null or does-not-throw assertion passes with a wrong implementation`() {
        val wrong: (List<Tick>, Long) -> List<dev.raul.oskar.learning.kotlin.cases.Candle> = { _, _ -> emptyList() }
        assertNotNull(wrong(FailingChecks.ticks, 60_000))                   // pasa: no dice nada del resultado
        assertTrue(runCatching { wrong(FailingChecks.ticks, 60_000) }.isSuccess)
        assertEquals(1, candles(FailingChecks.ticks, 60_000).size)          // esta sí distingue
        assertEquals(0, wrong(FailingChecks.ticks, 60_000).size)
    }

    @Test
    fun `every style in the catalogue fails with a non-empty message`() {
        for ((style, check) in FailingChecks.all) assertTrue(messageOf(check).isNotBlank(), style)
        assertEquals(8, FailingChecks.all.size)
    }
}
