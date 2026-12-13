package dev.raul.oskar.learning.kotlin.reactive

import dev.raul.oskar.learning.kotlin.contract.TransferApiContract
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.condition.EnabledIf
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.cache.CacheManager
import org.springframework.context.annotation.Import
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.test.web.reactive.server.WebTestClient
import org.testcontainers.DockerClientFactory

/** El mismo contrato de `contract`, ahora contra el sabor `reactive` (Netty en un puerto aleatorio). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = ["bank.fx.fake-failures=2"])
@Import(Containers::class)
@EnabledIf("dev.raul.oskar.learning.kotlin.reactive.ReactiveContractTest#docker")
class ReactiveContractTest : TransferApiContract() {

    @LocalServerPort var port: Int = 0
    @Autowired lateinit var db: DatabaseClient
    @Autowired lateinit var caches: CacheManager
    @Autowired lateinit var redis: ReactiveRedisConnectionFactory

    override val client: WebTestClient by lazy { WebTestClient.bindToServer().baseUrl("http://localhost:$port").build() }

    override fun resetState() = runBlocking {
        listOf(
            "DELETE FROM journal_entry",
            "UPDATE account SET balance = 1000.00, version = 0 WHERE id = 'ACC-00001234-82'",
            "UPDATE account SET balance = 250.00, version = 0 WHERE id = 'ACC-00005678-39'",
            "UPDATE account SET balance = 500.00, version = 0 WHERE id = 'ACC-00009012-28'",
        ).forEach { db.sql(it).fetch().rowsUpdated().awaitFirstOrNull() }
        caches.cacheNames.forEach { caches.getCache(it)?.clear() }
        redis.reactiveConnection.serverCommands().flushAll().awaitFirstOrNull()
        Unit
    }

    companion object {
        @JvmStatic
        fun docker(): Boolean = runCatching { DockerClientFactory.instance().isDockerAvailable }.getOrDefault(false)
    }
}
