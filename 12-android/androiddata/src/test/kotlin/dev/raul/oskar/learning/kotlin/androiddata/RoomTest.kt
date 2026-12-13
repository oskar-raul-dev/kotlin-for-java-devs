package dev.raul.oskar.learning.kotlin.androiddata

import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.cash.turbine.test
import dev.raul.oskar.learning.kotlin.cases.FakeBankApi
import dev.raul.oskar.learning.kotlin.cases.Money
import dev.raul.oskar.learning.kotlin.cases.TransferRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Room en Robolectric: base en memoria para lo de todos los días y `MigrationTestHelper` para la migración. */
@RunWith(AndroidJUnit4::class)
class RoomTest {

    private val context = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val db = LedgerDatabase.inMemory(context)
    private val dao = db.ledger()
    private val ana = "ACC-00001234-82"
    private val bea = "ACC-00005678-39"

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), LedgerDatabase::class.java)

    @After
    fun close() = db.close()

    @Test
    fun `the screen reads Room and refresh fills it from the server`() = runBlocking {
        val api = FakeBankApi()
        api.transfer(TransferRequest(ana, bea, Money.of("10.00"), "k-1"))
        val cache = MovementsCache(dao, api)
        assertNull(cache.account(ana).firstValue())
        assertTrue(cache.refresh(ana))
        assertEquals(Money.of("990.00"), cache.account(ana).firstValue()?.balance)
        assertEquals(1, cache.movements(ana).firstValue().size)
    }

    @Test
    fun `offline the cache keeps showing the last saved data`() = runBlocking {
        val api = FakeBankApi()
        val cache = MovementsCache(dao, api)
        cache.refresh(ana)
        api.online = false
        assertEquals(false, cache.refresh(ana))                                    // sin red: no rompe
        assertEquals(Money.of("1000.00"), cache.account(ana).firstValue()?.balance)  // y la pantalla sigue con lo guardado
    }

    @Test
    fun `a blocking query on the main thread throws`() {
        // Las pruebas de Robolectric corren en el hilo principal: Room lo detecta.
        val error = assertFailsWith<IllegalStateException> { dao.countBlocking() }
        assertTrue("main thread" in error.message.orEmpty())
    }

    @Test
    fun `a Room Flow emits on any change of the table - distinctUntilChanged filters it`() = runBlocking {
        val cache = MovementsCache(dao, FakeBankApi())
        dao.upsertMovements(listOf(MovementEntity(1, ana, "Pago", "D", 100)))
        cache.movementsRaw(ana).test {
            awaitItem()
            dao.upsertMovements(listOf(MovementEntity(2, bea, "Otra cuenta", "D", 100)))   // cambia otra cuenta
            assertEquals(1, awaitItem().size)                                               // y emite igual
            cancelAndIgnoreRemainingEvents()
        }
        cache.movements(ana).test {
            awaitItem()
            dao.upsertMovements(listOf(MovementEntity(3, bea, "Otra más", "D", 100)))
            expectNoEvents()                                                                // con distinctUntilChanged, no
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `migration 1 to 2 keeps the rows and adds the column`() {
        helper.createDatabase("migration.db", 1).apply {
            execSQL("INSERT INTO movement (entryId, accountId, description, direction, amountCents) VALUES (1, '$ana', 'Pago', 'D', 1050)")
            close()
        }
        val migrated = helper.runMigrationsAndValidate("migration.db", 2, true, MIGRATION_1_2)
        migrated.query("SELECT description, amountCents, bookedOn FROM movement").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Pago", c.getString(0))
            assertEquals(1050, c.getLong(1))
            assertTrue(c.isNull(2))
        }
    }

    @Test
    fun `opening a version 1 database without a migration fails`() {
        helper.createDatabase("no-migration.db", 1).close()
        assertFailsWith<IllegalStateException> { helper.runMigrationsAndValidate("no-migration.db", 2, true) }
    }

    private suspend fun <T> kotlinx.coroutines.flow.Flow<T>.firstValue(): T = first()
}
