package dev.raul.oskar.learning.kotlin.language16

import dev.raul.oskar.learning.kotlin.cases.ACC_EUR
import dev.raul.oskar.learning.kotlin.cases.ACC_OPS
import dev.raul.oskar.learning.kotlin.cases.ACC_USD
import dev.raul.oskar.learning.kotlin.cases.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class Language16Test {

    private val usd = AccountId(ACC_USD)
    private val ops = AccountId(ACC_OPS)
    private fun transfer(amount: String, to: AccountId = ops) = Transfer(usd, to, Money.of(amount), "k-1")

    @Test
    fun `the track really runs Kotlin 1_6_21`() {
        assertEquals("1.6.21", KotlinVersion.CURRENT.toString())
    }

    @Test
    fun `value class validates in init and Result is a legal return type`() {
        assertFailsWith<IllegalArgumentException> { AccountId("ACC-1") }
        assertTrue(validate(transfer("250.00"), Money.of("1000.00"), Money.of("500.00")).isSuccess)
        val error = (validate(transfer("250.00"), Money.of("100.00"), Money.of("500.00")).exceptionOrNull()
            as TransferException).error
        assertEquals(TransferError.InsufficientFunds(Money.of("100.00")), error)
        assertIs<TransferError.SameAccount>(
            (validate(transfer("1.00", to = usd), Money.of("9.00"), Money.of("9.00")).exceptionOrNull()
                as TransferException).error,
        )
    }

    @Test
    fun `a non exhaustive when statement silently ignores the missing branch`() {
        val out = mutableListOf<String>()
        auditLine(TransferError.Duplicate, out)                   // en 1.6 compila (con aviso suprimido)
        auditLine(TransferError.SameAccount, out)
        assertEquals(listOf("misma cuenta"), out)
    }

    @Test
    fun `minOrNull because min was hidden in 1_6`() {
        val balances = mapOf(usd to Money.of("10.00"), AccountId(ACC_EUR) to Money.of("5.00"))
        assertEquals(Money.of("5.00"), lowestBalance(balances))
        assertNull(lowestBalance(emptyMap()))
    }

    @Test
    fun `buildList Duration and uppercase are stable in 1_6`() {
        assertEquals(listOf("FROM;TO;AMOUNT", "$ACC_USD;$ACC_OPS;1.00 USD"), statementLines(listOf(transfer("1.00"))))
        assertEquals(300.seconds, IDEMPOTENCY_WINDOW)
        assertEquals(Channel.ONLINE, channelOf("online"))
    }

    @Test
    fun `until instead of the open range operator`() {
        val five = (1..5).map { transfer("$it.00") }
        assertEquals(listOf(2, 2, 1), batches(five, 2).map { it.size })
    }

    @Test
    fun `K1 needs an explicit cast after a boolean val`() {
        assertEquals("fondos: 5.00 USD", describe(TransferError.InsufficientFunds(Money.of("5.00"))))
    }

    @Test
    fun `an object without data prints its class name and hash`() {
        assertTrue(objectName(TransferError.Duplicate).startsWith("dev.raul.oskar.learning.kotlin.language16.TransferError\$Duplicate@"))
    }

    @Test
    fun `lambdas are still classes in 1_6`() {
        assertEquals("Function1<java.lang.String, java.lang.Integer>", accountLength.toString())
    }

    @Test
    fun `the toolchain sets jvmTarget to 17`() {
        assertEquals(61, classFileMajor(Transfer::class.java))
    }
}
