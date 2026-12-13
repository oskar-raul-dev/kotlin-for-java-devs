package dev.raul.oskar.learning.kotlin.r2dbc

import io.r2dbc.pool.ConnectionPool
import io.r2dbc.pool.ConnectionPoolConfiguration
import io.r2dbc.spi.Connection
import io.r2dbc.spi.ConnectionFactories
import io.r2dbc.spi.ConnectionFactory
import io.r2dbc.spi.ConnectionFactoryOptions
import io.r2dbc.spi.Row
import io.r2dbc.spi.Statement
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirst
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactive.awaitSingle
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import reactor.core.publisher.Flux
import java.time.Duration

/**
 * R2DBC desde corrutinas. La API de R2DBC devuelve `Publisher` (Reactive Streams); con kotlinx-coroutines-reactive se
 * escribe en estilo directo: `awaitSingle()` para un valor, `asFlow()` para muchos (`03-reactive/bridges`).
 *
 * La diferencia con JDBC que más pesa: no hay hilo bloqueado mientras la base responde, y la transacción vive en la
 * **conexión** (que se pasa explícitamente), no en un `ThreadLocal` del hilo.
 */

/** Dónde está la base: la URL de R2DBC y las credenciales, sobrescribibles por variables de entorno. */
data class R2dbcConfig(val url: String, val user: String?, val password: String?) {

    /** Una fábrica con pool (r2dbc-pool): el equivalente de HikariCP, con otra configuración. */
    fun pool(maxSize: Int = 4, acquireTimeout: Duration = Duration.ofSeconds(5)): ConnectionPool {
        val options = ConnectionFactoryOptions.parse(url).mutate().apply {
            user?.let { option(ConnectionFactoryOptions.USER, it) }
            password?.let { option(ConnectionFactoryOptions.PASSWORD, it) }
        }.build()
        val configuration = ConnectionPoolConfiguration.builder(ConnectionFactories.get(options))
            .initialSize(1)
            .maxSize(maxSize)
            .maxAcquireTime(acquireTimeout)
            .build()
        return ConnectionPool(configuration)
    }

    companion object {
        fun fromEnv(prefix: String, defaultUrl: String, defaultUser: String?, defaultPassword: String?) = R2dbcConfig(
            url = System.getenv("${prefix}_R2DBC_URL") ?: defaultUrl,
            user = System.getenv("${prefix}_USER") ?: defaultUser,
            password = System.getenv("${prefix}_PASSWORD") ?: defaultPassword,
        )
    }
}

/** ¿Responde la base? Para saltar pruebas si el contenedor no está arriba (como `DbConfig.isReachable`). */
suspend fun ConnectionFactory.isReachable(timeoutMillis: Long = 3_000): Boolean = try {
    withTimeoutOrNull(timeoutMillis) { useConnection { c -> c.validate(io.r2dbc.spi.ValidationDepth.REMOTE).awaitSingle() } } == true
} catch (e: Exception) {
    false
}

/** Una conexión, siempre cerrada (devuelta al pool) al final, también si el bloque falla o se cancela. */
suspend fun <T> ConnectionFactory.useConnection(block: suspend (Connection) -> T): T {
    val connection = create().awaitSingle()
    try {
        return block(connection)
    } finally {
        withContext(NonCancellable) { connection.close().awaitFirstOrNull() }
    }
}

/**
 * Una transacción: `beginTransaction`, el bloque y `commit`, o `rollback` si algo falla. Todas las sentencias del
 * bloque van por **la misma** conexión (el receptor): eso es lo que hace atómica la transacción en R2DBC.
 */
suspend fun <T> ConnectionFactory.inTransaction(block: suspend Connection.() -> T): T = useConnection { c ->
    c.beginTransaction().awaitFirstOrNull()
    try {
        c.block().also { c.commitTransaction().awaitFirstOrNull() }
    } catch (e: Throwable) {
        withContext(NonCancellable) { c.rollbackTransaction().awaitFirstOrNull() }
        throw e
    }
}

/** Liga los parámetros por posición (0, 1, …): el texto del marcador (`$1` o `?`) lo pone el dialecto. */
fun Statement.bindAll(vararg args: Any): Statement = apply { args.forEachIndexed { i, v -> bind(i, v) } }

/** Una sentencia de escritura: cuántas filas cambió. */
suspend fun Connection.update(sql: String, vararg args: Any): Long =
    createStatement(sql).bindAll(*args).execute().awaitFirst().rowsUpdated.awaitFirst()

/** Filas de una consulta dentro de una conexión ya abierta (por ejemplo, en una transacción). */
suspend fun <T : Any> Connection.queryList(sql: String, vararg args: Any, map: (Row) -> T): List<T> =
    Flux.from(createStatement(sql).bindAll(*args).execute())
        .flatMap { result -> result.map { row, _ -> map(row) } }
        .collectList()
        .awaitSingle()

/**
 * Una consulta como `Flow`, con su propia conexión. `Flux.usingWhen` toma la conexión al empezar a colectar y la
 * devuelve al terminar, al fallar **o al cancelar**: un `first()` sobre el flow no deja la conexión ocupada.
 * Es fría: no toca la base hasta que alguien colecta.
 */
fun <T : Any> ConnectionFactory.queryFlow(sql: String, vararg args: Any, map: (Row) -> T): Flow<T> =
    Flux.usingWhen(
        create(),
        { c -> Flux.from(c.createStatement(sql).bindAll(*args).execute()).flatMap { r -> r.map { row, _ -> map(row) } } },
        { c -> c.close() },
    ).asFlow()

/** Un valor de una columna con su tipo de Java; los drivers devuelven `Long`, `BigDecimal`, `String`… (o null). */
inline fun <reified T : Any> Row.value(name: String): T = requireNotNull(get(name, T::class.javaObjectType)) { "$name es NULL" }
