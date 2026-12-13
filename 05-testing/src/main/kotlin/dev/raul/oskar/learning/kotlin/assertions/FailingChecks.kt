package dev.raul.oskar.learning.kotlin.assertions

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.prop
import dev.raul.oskar.learning.kotlin.cases.Candle
import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.Tick
import dev.raul.oskar.learning.kotlin.cases.TransferReceipt
import dev.raul.oskar.learning.kotlin.cases.candles
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Las mismas dos comprobaciones, que fallan a propósito, escritas en los cuatro estilos de la lección. Los errores
 * sembrados son del caso: una transferencia en euros que acreditó 91.99 en vez de 92.00 (redondeo hacia abajo en vez
 * de HALF_EVEN) y una vela del Mercado con el mínimo mal calculado.
 */
object FailingChecks {
    val expectedCredit: Money = Money.of("92.00", Money.EUR)
    val receipt = TransferReceipt("TRF-000001", "ACC-00001234-82", "ACC-00009012-11", Money.of("100.00"), Money.of("91.99", Money.EUR))

    private fun usd(text: String) = Money.of(text)
    val ticks = listOf(Tick("ACME", 0, usd("100.00")), Tick("ACME", 10, usd("98.50")), Tick("ACME", 20, usd("101.25")))
    val expectedCandles = listOf(Candle("ACME", 0, usd("100.00"), usd("101.25"), usd("98.00"), usd("101.25"), 3))

    // --- kotlin.test (JUnit por debajo) ---
    fun kotlinTestCredit() = assertEquals(expectedCredit, receipt.credited)
    fun kotlinTestCandles() = assertEquals(expectedCandles, candles(ticks, 60_000))

    // --- Kotest: matchers infix ---
    fun kotestCredit() { receipt.credited shouldBe expectedCredit }
    fun kotestCandles() { candles(ticks, 60_000) shouldContainExactly expectedCandles }

    // --- AssertK: assertThat encadenado, con prop() para nombrar el campo ---
    fun assertkCredit() = assertThat(receipt).prop(TransferReceipt::credited).isEqualTo(expectedCredit)
    fun assertkCandles() = assertThat(candles(ticks, 60_000)).containsExactly(*expectedCandles.toTypedArray())

    // --- power-assert: un assertTrue plano, que el plugin del compilador reescribe (build.gradle.kts) ---
    fun powerAssertCredit() = assertTrue(receipt.credited == expectedCredit)
    fun powerAssertCandles() = assertTrue(candles(ticks, 60_000).single().low == expectedCandles.single().low)

    /** Los ocho, con su estilo, para la demo y las pruebas. */
    val all: List<Pair<String, () -> Unit>> = listOf(
        "kotlin.test · crédito" to ::kotlinTestCredit, "kotlin.test · velas" to ::kotlinTestCandles,
        "Kotest · crédito" to ::kotestCredit, "Kotest · velas" to ::kotestCandles,
        "AssertK · crédito" to ::assertkCredit, "AssertK · velas" to ::assertkCandles,
        "power-assert · crédito" to ::powerAssertCredit, "power-assert · velas" to ::powerAssertCandles,
    )
}
