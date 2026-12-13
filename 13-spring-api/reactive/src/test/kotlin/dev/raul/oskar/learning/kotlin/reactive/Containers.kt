package dev.raul.oskar.learning.kotlin.reactive

import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.springframework.boot.test.context.TestConfiguration
import org.testcontainers.containers.GenericContainer
import org.testcontainers.containers.wait.strategy.Wait
import org.testcontainers.postgresql.PostgreSQLContainer

/**
 * PostgreSQL y Valkey en Testcontainers, como beans con `@ServiceConnection`: Spring Boot arma el `DataSource` y la
 * conexión a Redis desde los contenedores. Valkey habla el protocolo de Redis, así que se declara como servicio "redis".
 * Como beans (y no campos estáticos), los contenedores viven lo que vive el contexto y se comparten entre clases que
 * usan la misma configuración.
 */
@TestConfiguration(proxyBeanMethods = false)
class Containers {
    @Bean
    @ServiceConnection
    fun postgres() = PostgreSQLContainer("postgres:17.2")

    @Bean
    @ServiceConnection(name = "redis")
    fun valkey(): GenericContainer<*> = GenericContainer("valkey/valkey:9.2.2-alpine")
        .withExposedPorts(6379)
        // Sin esperar el log, el contenedor "está listo" cuando abre el puerto, antes de aceptar comandos: las primeras
        // operaciones fallaban de vez en cuando (medido) y la caché lo tomaba como un fallo de escritura.
        .waitingFor(Wait.forLogMessage(".*Ready to accept connections.*\\n", 1))
}
