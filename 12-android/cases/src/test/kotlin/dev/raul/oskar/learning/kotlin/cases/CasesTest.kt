package dev.raul.oskar.learning.kotlin.cases

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CasesTest {
    @Test
    fun `transfer rules report every violation`() {
        val errors = TransferRules.validate("ACC-00001234-82", "nope", "10.001", Money.of("100.00"))
        assertEquals(listOf("to", "amount"), errors.map { it.field })
        assertTrue(TransferRules.validate("ACC-00001234-82", "ACC-00005678-39", "50.00", Money.of("100.00")).isEmpty())
        assertEquals("saldo insuficiente", TransferRules.validate("ACC-00001234-82", "ACC-00005678-39", "500.00", Money.of("100.00")).single().message)
    }

    @Test
    fun `the fake server is idempotent and can go offline`() = runTest {
        val api = FakeBankApi()
        val request = TransferRequest("ACC-00001234-82", "ACC-00005678-39", Money.of("10.00"), "k-1")
        assertEquals(api.transfer(request), api.transfer(request))
        assertEquals(1, api.applied)
        assertEquals(Money.of("990.00"), api.account("ACC-00001234-82").balance)
        api.online = false
        assertFailsWith<IOException> { api.account("ACC-00001234-82") }
    }

    @Test
    fun `the price feed is deterministic`() = runTest {
        assertEquals(priceFeed(7, 20).toList(), priceFeed(7, 20).toList())
        assertEquals(Candle("NVDA", "140.00".toBigDecimal(), "141.00".toBigDecimal(), "139.00".toBigDecimal(), "139.50".toBigDecimal()),
            candleOf(listOf("140.00", "141.00", "139.00", "139.50").mapIndexed { i, p -> Tick("NVDA", p.toBigDecimal(), i.toLong()) }))
    }
}
