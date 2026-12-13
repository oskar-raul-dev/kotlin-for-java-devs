package dev.raul.oskar.learning.kotlin.language14

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Language14Test {

    @Test
    fun `the track really runs Kotlin 1_4_32`() {
        assertEquals("1.4.32", KotlinVersion.CURRENT.toString())
    }

    @Test
    fun `parseQuote returns a sealed result because Result cannot be a return type in 1_4`() {
        assertEquals(QuoteResult.Found("ACME", Cents(10125)), parseQuote(" acme ; 101.25"))
        assertEquals(QuoteResult.Empty, parseQuote("   "))
        val invalid = parseQuote("ACME;abc")
        assertTrue(invalid is QuoteResult.Invalid && invalid.reason == "precio no numérico")
    }

    @Test
    fun `old string and char API still compiles in 1_4`() {
        assertEquals("ACME", normalizeTicker(" acme "))
        assertEquals("Acme", displayName("aCME"))
        // 'A' + 'C' + 'M' + 'E' = 65 + 67 + 77 + 69 = 278; 278 % 97 = 84
        assertEquals(84, checksum("ACME"))
    }

    @Test
    fun `inline class wraps without a box in the signature and adds`() {
        assertEquals(Cents(300), Cents(100) + Cents(200))
        assertEquals("1.25", Cents(125).toUsd().toPlainString())
    }

    @Test
    fun `maxByOrNull and minByOrNull were the new 1_4 names`() {
        val quotes = listOf(QuoteResult.Found("ACME", Cents(10000)), QuoteResult.Found("NUBE", Cents(735)))
        assertEquals("ACME" to "NUBE", bestAndWorst(quotes)!!.let { it.first.ticker to it.second.ticker })
        assertNull(bestAndWorst(emptyList()))
    }

    @Test
    fun `buildList needs two opt-ins in 1_4 but works`() {
        assertEquals(listOf("TICKER;PRICE", "ACME;1.00"), quoteLines(listOf(QuoteResult.Found("ACME", Cents(100)))))
    }

    @Test
    fun `values creates a new array on every call`() {
        assertEquals(Exchange.NORTH, Exchange.byCode("XNOR"))
        assertTrue(Exchange.values() !== Exchange.values())
    }

    @Test
    fun `what 1_4 did bring - fun interface, trailing comma, ArrayDeque, runningFold`() {
        assertTrue(positive.accepts(1) && !positive.accepts(0))
        assertEquals("ACME > 1.00", alert("ACME", Cents(100)))
        assertEquals(300.0, Window(3).push(100).push(200).push(300).push(400).average())
        assertEquals(listOf(0L, 5L, 2L, 10L), cumulative(listOf(5, -3, 8)))
    }

    @Test
    fun `default jvmTarget of 1_4 is 1_6, class file version 50`() {
        assertEquals(50, classFileMajor(Window::class.java))
    }

    @Test
    fun `a lambda is its own class and prints as FunctionN`() {
        assertEquals("Function1<java.lang.String, java.lang.Integer>", describeLambda(tickerLength))
    }
}
