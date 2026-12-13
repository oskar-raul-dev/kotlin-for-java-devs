package dev.raul.oskar.learning.kotlin.testcontainers

import org.testcontainers.DockerClientFactory
import org.testcontainers.containers.JdbcDatabaseContainer
import org.testcontainers.mysql.MySQLContainer
import org.testcontainers.postgresql.PostgreSQLContainer
import java.sql.Connection
import java.sql.DriverManager
import java.util.concurrent.atomic.AtomicInteger

/**
 * Las imágenes, fijadas por versión como en `docker/postgres` y `docker/mysql` (multi-arquitectura: nativas en Apple
 * Silicon). Testcontainers 2.0 movió las clases a paquetes por módulo (`org.testcontainers.postgresql`).
 */
const val POSTGRES_IMAGE = "postgres:17.2"
const val MYSQL_IMAGE = "mysql:8.4.3"

/** ¿Hay Docker? Sin él, las pruebas de la lección quedan SKIPPED (la decisión del curso), no fallan. */
fun dockerAvailable(): Boolean = runCatching { DockerClientFactory.instance().isDockerAvailable }.getOrDefault(false)

fun postgresContainer(): PostgreSQLContainer = PostgreSQLContainer(POSTGRES_IMAGE)
fun mysqlContainer(): MySQLContainer = MySQLContainer(MYSQL_IMAGE)

/** Una conexión nueva a la base del contenedor: la URL trae el puerto aleatorio del host (nunca uno fijo). */
fun JdbcDatabaseContainer<*>.connect(): Connection = DriverManager.getConnection(jdbcUrl, username, password)

/**
 * El patrón de contenedor único: un `object` que arranca su contenedor la primera vez que alguien lo pide y lo deja
 * vivo hasta que termina la JVM (Ryuk, el contenedor guardián de Testcontainers, lo borra al final). Todas las clases
 * de prueba comparten la misma base, así que cada prueba prepara y borra sus datos.
 */
open class SharedContainer<C : JdbcDatabaseContainer<*>>(private val create: () -> C) {
    private val startCount = AtomicInteger()
    val starts: Int get() = startCount.get()

    val container: C by lazy { create().also { it.start(); startCount.incrementAndGet() } }
}

object SharedPostgres : SharedContainer<PostgreSQLContainer>(::postgresContainer)
object SharedMysql : SharedContainer<MySQLContainer>(::mysqlContainer)
