package dev.raul.oskar.learning.kotlin.di

import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import dev.raul.oskar.learning.kotlin.cases.Money
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.error.InstanceCreationException
import org.koin.core.error.NoDefinitionFoundException
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotSame
import kotlin.test.assertSame

/** Koin en la JVM pura: el grafo es un DSL; lo que falta aparece al pedirlo, no al compilar. */
class KoinTest {

    @After
    fun stop() = stopKoin()

    @Test
    fun `the same app with Koin sends a transfer`() = runBlocking {
        val koin = startKoin { modules(koinBankModule) }.koin
        val service = koin.get<TransferService>()
        assertEquals(1L, service.send("ACC-00001234-82", "ACC-00005678-39", Money.of("10.00")))
        assertSame(koin.get<dev.raul.oskar.learning.kotlin.cases.BankApi>(), koin.get())     // single: la misma
    }

    @Test
    fun `a missing dependency compiles and fails at runtime`() {
        val koin = startKoin { modules(koinBrokenModule) }.koin
        // Koin 4.2 envuelve el error: InstanceCreationException con la NoDefinitionFoundException como causa (medido).
        val error = assertFailsWith<InstanceCreationException> { koin.get<TransferService>() }
        assertIs<NoDefinitionFoundException>(error.cause)
    }

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `verify finds the missing dependency in a test, before running the app`() {
        koinBankModule.verify(extraTypes = listOf(java.time.Clock::class))
        assertFailsWith<Exception> { koinBrokenModule.verify() }
    }

    @Test
    fun `a screen object declared as single is shared and outlives the screen`() {
        val koin = startKoin { modules(koinWrongScopeModule) }.koin
        val first = koin.get<TransferDraft>().apply { amount = "500.00" }
        val nextScreen = koin.get<TransferDraft>()
        assertSame(first, nextScreen)
        assertEquals("500.00", nextScreen.amount)                       // la pantalla nueva ve el borrador de la anterior
        stopKoin()
        val koin2 = startKoin { modules(koinBankModule) }.koin
        assertNotSame(koin2.get<TransferDraft>(), koin2.get<TransferDraft>())   // factory: uno nuevo cada vez
    }

    @Test
    fun `the manual graph needs no framework`() = runBlocking {
        val graph = ManualGraph(api = FakeBankApi())
        assertEquals(1L, graph.transferViewModel().send("10.00"))
    }
}
