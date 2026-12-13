package dev.raul.oskar.learning.kotlin.web

import dev.raul.oskar.learning.kotlin.kmp.Cents
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Corre en JS (Node) y en Wasm (Node): el mismo motor, dos compiladores. */
class WebTest {

    @Test
    fun `tiers go down with volume`() {
        assertEquals(10, commissionBps(0))
        assertEquals(5, commissionBps(10_000))
        assertEquals(2, commissionBps(100_000))
        assertFailsWith<IllegalArgumentException> { commissionBps(-1) }
    }

    @Test
    fun `commission is notional times tier with a minimum fee`() {
        assertEquals(Cents(501), commission(Cents(10_012), 50, 2_000))        // 5006.00 × 10 pb = 5.006 → 5.01
        assertEquals(Cents(100), commission(Cents(735), 10, 2_000))           // 0.0735 → mínimo 1.00
        assertEquals(Cents(2_002), commission(Cents(10_012), 1_000, 500_000)) // 100120.00 × 2 pb = 20.024 → 20.02
    }

    @Test
    fun `the exported api uses Int at the border`() {
        assertEquals(501, commissionCents(10_012, 50, 2_000))
        assertEquals("5 pb", tierLabel(50_000))
        assertEquals("$1,234.56", formatUsd(123_456))
    }
}
