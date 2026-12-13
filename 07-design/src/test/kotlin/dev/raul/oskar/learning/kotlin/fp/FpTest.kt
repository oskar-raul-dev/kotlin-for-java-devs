package dev.raul.oskar.learning.kotlin.fp

import arrow.core.Either
import arrow.core.left
import arrow.core.nonEmptyListOf
import dev.raul.oskar.learning.kotlin.cases.Money
import java.io.IOException
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class FpTest {
    private val ana = AccountId("ACC-00001234-82")
    private val bea = AccountId("ACC-00005678-39")
    private val frozen = AccountId("ACC-00009999-01")

    private fun service() = FunctionalTransferService(
        listOf(
            Account(ana, Money.of("1000.00")),
            Account(bea, Money.of("250.00", Money.EUR)),
            Account(frozen, Money.of("10.00"), frozen = true),
        ),
    ) { from, to -> if (from == Money.USD && to == Money.EUR) BigDecimal("0.92") else throw IOException("sin tasa $from/$to") }

    @Test
    fun `validateFirst stops at the first error`() {
        val bad = RawTransferRequest("ACC-1", "ACC-2", "-5", "XYZ")
        assertEquals(FieldError.InvalidAccountId("ACC-1").left(), validateFirst(bad))
    }

    @Test
    fun `validateAll accumulates every field error in a NonEmptyList`() {
        val bad = RawTransferRequest("ACC-1", "ACC-2", "-5", "XYZ")
        assertEquals(
            nonEmptyListOf(
                FieldError.InvalidAccountId("ACC-1"),
                FieldError.InvalidAccountId("ACC-2"),
                FieldError.UnsupportedCurrency("XYZ"),
                FieldError.InvalidAmount("-5"),
            ).left(),
            validateAll(bad),
        )
    }

    @Test
    fun `validation returns ALL the errors for every combination of invalid fields`() {
        // Las 16 combinaciones de cuatro campos válidos o inválidos: tantos errores como campos inválidos.
        val valid = listOf(ana.value, bea.value, "10.00", "USD")
        val invalid = listOf("x", "y", "0", "XYZ")
        for (mask in 0 until 16) {
            val fields = (0..3).map { if (mask shr it and 1 == 1) invalid[it] else valid[it] }
            val result = validateAll(RawTransferRequest(fields[0], fields[1], fields[2], fields[3]))
            val expected = Integer.bitCount(mask)
            if (expected == 0) assertIs<Either.Right<TransferRequest>>(result)
            else assertEquals(expected, result.leftOrNull()!!.size, "máscara $mask: $result")
        }
    }

    @Test
    fun `a rule that needs two valid fields runs after accumulation`() {
        assertEquals(nonEmptyListOf(FieldError.SameAccount).left(), validateAll(RawTransferRequest(ana.value, ana.value, "1", "USD")))
    }

    @Test
    fun `the service maps each outcome to an HTTP status`() {
        val s = service()
        assertEquals(201, s.respond(RawTransferRequest(ana.value, bea.value, "100.00", "USD")).first)
        assertEquals(Money.of("900.00"), s.balance(ana))
        assertEquals(Money.of("342.00", Money.EUR), s.balance(bea))
        assertEquals(400, s.respond(RawTransferRequest("x", bea.value, "1", "USD")).first)
        assertEquals(404, s.respond(RawTransferRequest("ACC-00000000-00", bea.value, "1", "USD")).first)
        assertEquals(423, s.respond(RawTransferRequest(frozen.value, ana.value, "1", "USD")).first)
        assertEquals(422, s.respond(RawTransferRequest(ana.value, bea.value, "5000.00", "USD")).first)
        assertEquals(503, s.respond(RawTransferRequest(bea.value, ana.value, "1.00", "EUR")).first)   // EUR→USD lanza
    }

    @Test
    fun `a failed transfer changes nothing`() {
        val s = service()
        val result = s.transfer(RawTransferRequest(ana.value, bea.value, "5000.00", "USD"))
        assertEquals(BankError.InsufficientFunds(Money.of("1000.00"), Money.of("5000.00")).left(), result)
        assertEquals(Money.of("1000.00"), s.balance(ana))
    }

    @Test
    fun `the exception of the Java client becomes a value at the boundary`() {
        val error = service().transfer(RawTransferRequest(bea.value, ana.value, "1.00", "EUR")).leftOrNull()
        assertEquals(BankError.FxUnavailable("EUR/USD", "sin tasa EUR/USD"), error)
    }

    @Test
    fun `an exception thrown inside either does not become a Left`() {
        assertEquals(BigDecimal("1.5"), unsafeParse("1.5").getOrNull())
        assertFailsWith<NumberFormatException> { unsafeParse("uno") }   // se escapa del bloque
    }

    @Test
    fun `optics modify deep fields like nested copy does`() {
        val profile = AccountProfile(ana.value, Owner("Ana", "ana@example.com"), Limits(Money.of("500.00"), Money.of("5000.00")))
        val viaOptics = raiseDailyLimit(profile, Money.of("250.00"))
        assertEquals(raiseDailyLimitWithCopy(profile, Money.of("250.00")), viaOptics)
        assertEquals(Money.of("750.00"), AccountProfile.limits.daily.get(viaOptics))
        assertEquals("ana@banco.test", ownerEmail.set(profile, "ana@banco.test").owner.email)
        assertTrue(profile.limits.daily == Money.of("500.00"))         // el original no cambió
    }
}
