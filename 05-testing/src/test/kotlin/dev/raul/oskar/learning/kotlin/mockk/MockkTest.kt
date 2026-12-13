package dev.raul.oskar.learning.kotlin.mockk

import dev.raul.oskar.learning.kotlin.cases.Account
import dev.raul.oskar.learning.kotlin.cases.AccountRepository
import dev.raul.oskar.learning.kotlin.cases.FxRateClient
import dev.raul.oskar.learning.kotlin.cases.FxUnavailable
import dev.raul.oskar.learning.kotlin.cases.IdGenerator
import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.OrderBook
import dev.raul.oskar.learning.kotlin.cases.TransferService
import io.mockk.MockKException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import java.math.BigDecimal
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * El `TransferService` del Banco aislado con MockK: un `FxRateClient` (`suspend`) y un repositorio mockeados, el
 * `object` de ids y una función de extensión reemplazados, y las trampas de cada cosa.
 */
class MockkTest {
    private val ana = Account("ACC-00001234-82", Money.USD, Money.of("1000.00"))
    private val bea = Account("ACC-00005678-39", Money.USD, Money.of("250.00"))
    private val eve = Account("ACC-00009012-11", Money.EUR, Money.of("50.00", Money.EUR))

    private val repo = mockk<AccountRepository>(relaxUnitFun = true)   // save() devuelve Unit sin configurarlo
    private val fx = mockk<FxRateClient>()
    private val service = TransferService(repo, fx)

    init {
        listOf(ana, bea, eve).forEach { a -> every { repo.find(a.id) } returns a }
    }

    // mockkObject y mockkStatic cambian algo global de la JVM: sin esto, contaminan las pruebas que vengan después.
    @AfterTest
    fun cleanUp() = unmockkAll()

    @Test
    fun `same currency - both accounts saved and no rate requested`() = runTest {
        service.transfer(ana.id, bea.id, Money.of("100.00"))
        verify { repo.save(ana.copy(balance = Money.of("900.00"))) }
        verify { repo.save(bea.copy(balance = Money.of("350.00"))) }
        coVerify(exactly = 0) { fx.rate(any(), any()) }
    }

    @Test
    fun `another currency - the rate is requested exactly once with coEvery and coVerify`() = runTest {
        coEvery { fx.rate(Money.USD, Money.EUR) } returns BigDecimal("0.92")
        val receipt = service.transfer(ana.id, eve.id, Money.of("100.00"))
        assertEquals(Money.of("92.00", Money.EUR), receipt.credited)
        coVerify(exactly = 1) { fx.rate(Money.USD, Money.EUR) }
        confirmVerified(fx)                                   // y ninguna otra llamada al cliente
    }

    @Test
    fun `a client failure becomes FxUnavailable and nothing is saved`() = runTest {
        coEvery { fx.rate(any(), any()) } throws IllegalStateException("503")
        val error = assertFailsWith<FxUnavailable> { service.transfer(ana.id, eve.id, Money.of("10.00")) }
        assertEquals("503", error.cause?.message)
        verify(exactly = 0) { repo.save(any()) }
    }

    @Test
    fun `cancellation is not translated - it is rethrown as is`() = runTest {
        coEvery { fx.rate(any(), any()) } throws CancellationException("cancelada")
        assertFailsWith<CancellationException> { service.transfer(ana.id, eve.id, Money.of("10.00")) }
        verify(exactly = 0) { repo.save(any()) }
    }

    @Test
    fun `slot and capture - the arguments of every save in order`() = runTest {
        val saved = mutableListOf<Account>()
        val last = slot<Account>()
        every { repo.save(capture(saved)) } answers { }
        service.transfer(ana.id, bea.id, Money.of("1.00"))
        assertEquals(listOf(ana.id, bea.id), saved.map { it.id })
        every { repo.save(capture(last)) } answers { }
        service.transfer(bea.id, ana.id, Money.of("1.00"))
        assertEquals(ana.id, last.captured.id)                 // un slot guarda solo el último
    }

    @Test
    fun `a strict mock fails on a call nobody configured`() = runTest {
        val strict = mockk<FxRateClient>()
        assertFailsWith<MockKException> { strict.rate(Money.USD, Money.EUR) }
    }

    @Test
    fun `a relaxed mock answers everything - the missing setup passes in silence`() = runTest {
        val relaxed = mockk<FxRateClient>(relaxed = true)
        // Medido con MockK 1.14.13: un BigDecimal sin configurar sale como 0 y la transferencia acredita 0.00 EUR.
        val receipt = TransferService(repo, relaxed).transfer(ana.id, eve.id, Money.of("100.00"))
        assertEquals(Money.zero(Money.EUR), receipt.credited)
    }

    @Test
    fun `mockkObject replaces a singleton for the whole JVM until unmocked`() = runTest {
        mockkObject(IdGenerator)
        every { IdGenerator.next() } returns "TRF-FIXED"
        assertEquals("TRF-FIXED", service.transfer(ana.id, bea.id, Money.of("1.00")).id)
        unmockkAll()
        assertNotEquals("TRF-FIXED", IdGenerator.next())
    }

    @Test
    fun `mockkStatic on a top-level extension needs the file class name`() {
        mockkStatic(FEES_FILE_CLASS)
        every { any<Money>().withFee(any()) } returns Money.of("0.01")
        assertEquals(Money.of("0.01"), Money.of("100.00").withFee())
        unmockkAll()
        assertEquals(Money.of("100.25"), Money.of("100.00").withFee())
        // Si el archivo se renombra, el código compila igual y la prueba falla en ejecución.
        assertFailsWith<ClassNotFoundException> { mockkStatic("dev.raul.oskar.learning.kotlin.mockk.MoneyFeesKt") }
    }

    @Test
    fun `final classes are mocked without opening them`() {
        val book = mockk<OrderBook>()                          // OrderBook es final (como toda clase de Kotlin)
        every { book.bestBid() } returns 10_000
        assertEquals(10_000, book.bestBid())
    }

    @Test
    fun `Mockito's any() trap - a null platform value fails before reaching the call`() {
        val error = assertFailsWith<NullPointerException> { currencyOf(System.getProperty("no.such.property")) }
        assertTrue("must not be null" in error.message.orEmpty(), error.message)
    }

    @Test
    fun `the same rules with fakes check state instead of calls`() = runTest {
        val fakeRepo = InMemoryAccountRepository(ana, eve)
        val fakeFx = FixedFxRateClient(mapOf((Money.USD to Money.EUR) to BigDecimal("0.92")))
        TransferService(fakeRepo, fakeFx).transfer(ana.id, eve.id, Money.of("100.00"))
        assertEquals(Money.of("142.00", Money.EUR), fakeRepo.find(eve.id)!!.balance)
        assertEquals(1, fakeFx.calls)
        val broken = InMemoryAccountRepository(ana, eve)
        assertFailsWith<FxUnavailable> { TransferService(broken, FixedFxRateClient(emptyMap())).transfer(ana.id, eve.id, Money.of("1.00")) }
        assertEquals(emptyList(), broken.saves)
    }
}
