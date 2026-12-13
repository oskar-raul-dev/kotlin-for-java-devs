package dev.raul.oskar.learning.kotlin.androiddata

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** DataStore no necesita Android: corre en la JVM pura sobre un archivo temporal. */
class DataStoreTest {
    private val dir = Files.createTempDirectory("datastore").toFile()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @After
    fun cleanUp() {
        scope.cancel()
        dir.deleteRecursively()
    }

    @Test
    fun `preferences are written transactionally and read as a Flow`() = runBlocking {
        val settings = Settings.create(dir.resolve("settings.preferences_pb"), scope)
        assertNull(settings.selectedAccount.first())
        settings.selectAccount("ACC-00005678-39")
        assertEquals("ACC-00005678-39", settings.selectedAccount.first())
    }

    @Test
    fun `two DataStores on the same file throw`() = runBlocking {
        val file = dir.resolve("same.preferences_pb")
        val first = Settings.create(file, scope)
        first.selectAccount("ACC-00001234-82")
        val second = Settings.create(file, scope)
        val error = assertFailsWith<IllegalStateException> { second.selectedAccount.first() }
        assertEquals(true, error.message?.contains("multiple DataStores"))
    }
}
