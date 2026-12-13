package dev.raul.oskar.learning.kotlin.mockk

import dev.raul.oskar.learning.kotlin.cases.Account
import dev.raul.oskar.learning.kotlin.cases.FxRateClient
import dev.raul.oskar.learning.kotlin.cases.FxUnavailable
import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.TransferService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import java.math.BigDecimal

/** `./gradlew -p 05-testing run -Plesson=mockk`: el `TransferService` con un fake y con un mock. */
fun main() = runBlocking {
    val ana = Account("ACC-00001234-82", Money.USD, Money.of("1000.00"))
    val eve = Account("ACC-00009012-11", Money.EUR, Money.of("50.00", Money.EUR))

    val repo = InMemoryAccountRepository(ana, eve)
    val fx = mockk<FxRateClient>()
    coEvery { fx.rate(Money.USD, Money.EUR) } returns BigDecimal("0.92")

    val receipt = TransferService(repo, fx).transfer(ana.id, eve.id, Money.of("100.00"))
    println("Comprobante: $receipt")
    println("Guardadas (fake): ${repo.saves.map { "${it.id}=${it.balance}" }}")
    coVerify(exactly = 1) { fx.rate(Money.USD, Money.EUR) }
    println("La tasa se pidió una sola vez (coVerify)")

    coEvery { fx.rate(any(), any()) } throws IllegalStateException("503 del proveedor")
    val failure = runCatching { TransferService(repo, fx).transfer(ana.id, eve.id, Money.of("1.00")) }.exceptionOrNull()
    println("Con el cliente caído: ${failure?.javaClass?.simpleName} (${(failure as? FxUnavailable)?.message})")
    println("Comisión de 100.00 USD: ${Money.of("100.00").withFee()}")
}
