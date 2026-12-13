package dev.raul.oskar.learning.kotlin.di

import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dagger.hilt.android.testing.UninstallModules
import dev.raul.oskar.learning.kotlin.cases.BankApi
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import dev.raul.oskar.learning.kotlin.cases.Money
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.IOException
import javax.inject.Inject
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

/**
 * Hilt en Robolectric: `@HiltAndroidTest` + `HiltTestApplication` arman un componente de prueba por clase. Con
 * `@UninstallModules` se saca un módulo de producción y `@BindValue` pone en su lugar un valor de la prueba.
 */
@HiltAndroidTest
@UninstallModules(BankModule::class)
@Config(application = HiltTestApplication::class)
@RunWith(AndroidJUnit4::class)
class HiltTest {

    @get:Rule
    val hilt = HiltAndroidRule(this)

    @BindValue
    @JvmField
    val api: BankApi = FakeBankApi().apply { online = false }

    @BindValue
    @JvmField
    val clock: java.time.Clock = java.time.Clock.fixed(java.time.Instant.parse("2026-10-07T12:00:00Z"), java.time.ZoneOffset.UTC)

    @Inject
    lateinit var service: TransferService

    @Inject
    lateinit var sameApi: BankApi

    @Before
    fun inject() = hilt.inject()

    @Test
    fun `the graph is built by Hilt and the test value replaces the production module`() {
        assertSame(api, sameApi)
        assertEquals("2026-10-07T12:00:00Z", service.stamp())
        assertFailsWith<IOException> { runBlocking { service.send("ACC-00001234-82", "ACC-00005678-39", Money.of("1.00")) } }
    }

    @Test
    fun `a new TransferService per injection - no scope means a new instance`() {
        val other = TransferService(sameApi, RandomKeys(), clock)
        assertEquals(other.stamp(), service.stamp())
    }
}
