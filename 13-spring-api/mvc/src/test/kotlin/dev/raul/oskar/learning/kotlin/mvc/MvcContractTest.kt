package dev.raul.oskar.learning.kotlin.mvc

import dev.raul.oskar.learning.kotlin.contract.TransferApiContract
import org.junit.jupiter.api.condition.EnabledIf
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.cache.CacheManager
import org.springframework.context.annotation.Import
import org.springframework.core.io.ClassPathResource
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.jdbc.datasource.init.ScriptUtils
import org.springframework.test.web.reactive.server.WebTestClient
import org.testcontainers.DockerClientFactory
import javax.sql.DataSource

/**
 * El contrato de `contract` contra el sabor `mvc`, por HTTP real (puerto aleatorio). El proveedor falso de tasas falla
 * sus dos primeras llamadas (`bank.fx.fake-failures=2`), y los reintentos lo absorben. Sin Docker, SKIPPED.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = ["bank.fx.fake-failures=2"])
@Import(Containers::class)
@EnabledIf("dev.raul.oskar.learning.kotlin.mvc.MvcContractTest#docker")
class MvcContractTest : TransferApiContract() {

    @LocalServerPort var port: Int = 0
    @Autowired lateinit var dataSource: DataSource
    @Autowired lateinit var local: CacheManager
    @Autowired lateinit var redis: RedisConnectionFactory

    override val client: WebTestClient by lazy { WebTestClient.bindToServer().baseUrl("http://localhost:$port").build() }

    override fun resetState() {
        dataSource.connection.use { ScriptUtils.executeSqlScript(it, ClassPathResource("reset.sql")) }
        local.cacheNames.forEach { local.getCache(it)?.clear() }
        redis.connection.use { it.serverCommands().flushAll() }
    }

    companion object {
        @JvmStatic
        fun docker(): Boolean = runCatching { DockerClientFactory.instance().isDockerAvailable }.getOrDefault(false)
    }
}
