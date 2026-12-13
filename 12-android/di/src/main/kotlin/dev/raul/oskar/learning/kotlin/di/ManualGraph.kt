package dev.raul.oskar.learning.kotlin.di

import dev.raul.oskar.learning.kotlin.cases.BankApi
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import java.time.Clock

/**
 * Sin framework: el grafo armado a mano. Para una app chica puede ser lo más claro: todo es código normal, el
 * compilador revisa todo y no hay magia. Crece mal cuando hay muchos scopes y pantallas.
 */
class ManualGraph(
    val api: BankApi = FakeBankApi(),
    val clock: Clock = Clock.systemUTC(),
    val keys: KeyGenerator = RandomKeys(),
) {
    fun transferService() = TransferService(api, keys, clock)
    fun transferViewModel() = TransferViewModel(transferService())
}
