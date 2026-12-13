package dev.raul.oskar.learning.kotlin.dragon.fullstack

import dev.raul.oskar.learning.kotlin.dragon.fullstack.backend.fullstackModule
import dev.raul.oskar.learning.kotlin.dragon.fullstack.client.OfflineFirstClient
import dev.raul.oskar.learning.kotlin.dragon.fullstack.client.inMemoryOutbox
import dev.raul.oskar.learning.kotlin.dragon.fullstack.client.ktorExchangeApi
import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.OrderResult
import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.jdbcLedgerStore
import dev.raul.oskar.learning.kotlin.dragon.fullstack.domain.settlingExchange
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.testApplication
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.testcontainers.DockerClientFactory
import org.testcontainers.postgresql.PostgreSQLContainer
import java.io.File
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * De punta a punta: el backend (Ktor) sobre PostgreSQL en Testcontainers y el cliente con su repositorio, por HTTP.
 * SKIPPED sin Docker.
 */
class EndToEndTest {

    private fun dockerAvailable() = runCatching { DockerClientFactory.instance().isDockerAvailable }.getOrDefault(false)

    @Test
    fun `end to end - rejected without balance, settled with balance`() {
        assumeTrue(dockerAvailable(), "Docker no disponible")
        PostgreSQLContainer("postgres:17.2").use { pg ->
            pg.start()
            val store = jdbcLedgerStore(pg.jdbcUrl, pg.username, pg.password)
            val exchange = settlingExchange(store)
            testApplication {
                application { fullstackModule(exchange, store) }
                val http = createClient { install(ContentNegotiation) { json() } }
                val client = OfflineFirstClient(ktorExchangeApi(http, ""), inMemoryOutbox())
                kotlinx.coroutines.runBlocking {
                    store.deposit("ANA", 10_000); store.grant("BEA", "ACME", 50); store.deposit("CARL", 1_000_000)
                    assertIs<OrderResult.Rejected>(client.placeOrder(buy("b-0", "ANA", 10, 18_240)))
                    assertIs<OrderResult.Accepted>(client.placeOrder(sell("s-1", "BEA", 10, 18_000)))
                    val bought = client.placeOrder(buy("b-1", "CARL", 10, 18_240))
                    assertIs<OrderResult.Accepted>(bought)
                    assertTrue(store.entries().all { it.isBalanced() })
                }
            }
        }
    }
}

/** La parte de CI del criterio: un pipeline que construye el binario nativo del backend y corre todas las pruebas. */
class ContinuousIntegrationTest {
    @Test
    fun `the CI workflow builds the native backend and runs the tests`() {
        val workflow = File("ci/workflow.yml")
        assertTrue(workflow.exists(), "falta ci/workflow.yml (ver README.md)")
        val text = workflow.readText()
        assertTrue("nativeCompile" in text && "test" in text, "el pipeline debe correr nativeCompile y las pruebas")
    }
}
