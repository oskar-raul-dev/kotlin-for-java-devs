package dev.raul.oskar.learning.kotlin.di

import dev.raul.oskar.learning.kotlin.cases.BankApi
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import java.time.Clock

/**
 * El mismo grafo con Koin: un DSL que se evalúa al pedir cada objeto. No hay generación de código ni validación al
 * compilar: una dependencia que falta explota **al ejecutar** (o en una prueba con `verify()`).
 */
val koinBankModule = module {
    single<BankApi> { FakeBankApi() }
    single<Clock> { Clock.systemUTC() }
    single<KeyGenerator> { RandomKeys() }
    factory { TransferService(get(), get(), get()) }
    factory { TransferDraft() }                         // de pantalla: una nueva cada vez
    viewModel { TransferViewModel(get()) }
}

/** Un módulo al que le falta el `BankApi`: compila igual. */
val koinBrokenModule = module {
    single<Clock> { Clock.systemUTC() }
    single<KeyGenerator> { RandomKeys() }
    factory { TransferService(get(), get(), get()) }
}

/** El scope equivocado: el borrador de una pantalla como `single` sobrevive a la pantalla y se comparte entre todas. */
val koinWrongScopeModule = module {
    single { TransferDraft() }
}
