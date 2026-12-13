package dev.raul.oskar.learning.kotlin.di

import android.app.Application
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent
import dev.raul.oskar.learning.kotlin.cases.BankApi
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import java.time.Clock
import javax.inject.Singleton

/** `@HiltAndroidApp`: Hilt genera el componente raíz y lo cuelga de la `Application`. */
@HiltAndroidApp
class DiApp : Application()

/**
 * Lo que Hilt no sabe construir solo: interfaces y clases de terceros. `@InstallIn(SingletonComponent::class)` + `@Singleton`
 * = una instancia por proceso. Si falta un binding, **no compila**: el error sale de KSP al construir el módulo.
 */
@Module
@InstallIn(SingletonComponent::class)
object BankModule {
    @Provides
    @Singleton
    fun bankApi(): BankApi = FakeBankApi()

    @Provides
    fun clock(): Clock = Clock.systemUTC()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class KeysModule {
    @Binds
    abstract fun keys(impl: RandomKeys): KeyGenerator
}
