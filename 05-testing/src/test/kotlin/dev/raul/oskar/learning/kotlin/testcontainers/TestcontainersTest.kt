package dev.raul.oskar.learning.kotlin.testcontainers

import org.junit.jupiter.api.MethodOrderer
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.TestMethodOrder
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * La trampa del campo de instancia: JUnit crea una instancia de la clase por método, así que un `@Container` en una
 * propiedad arranca **un contenedor por prueba**. `disabledWithoutDocker = true` deja las pruebas SKIPPED sin Docker.
 */
@Testcontainers(disabledWithoutDocker = true)
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class PerTestContainerTest {
    @Container
    val postgres: PostgreSQLContainer = postgresContainer()

    @Test @Order(1)
    fun `first test records its container`() { ids += postgres.containerId }

    @Test @Order(2)
    fun `second test gets another container`() {
        ids += postgres.containerId
        assertEquals(2, ids.size)
        assertNotEquals(ids[0], ids[1])
    }

    companion object { private val ids = mutableListOf<String>() }
}

/** El arreglo de JUnit: el contenedor en un campo estático (`companion object` + `@JvmField`), uno para la clase. */
@Testcontainers(disabledWithoutDocker = true)
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class PerClassContainerTest {
    @Test @Order(1)
    fun `first test records the container`() { ids += postgres.containerId }

    @Test @Order(2)
    fun `second test sees the same one`() {
        ids += postgres.containerId
        assertEquals(1, ids.toSet().size)
    }

    companion object {
        @Container @JvmField
        val postgres: PostgreSQLContainer = postgresContainer()
        private val ids = mutableListOf<String>()
    }
}

/** El contenedor único (`SharedPostgres`): uno para toda la suite, aunque lo pidan varias clases. */
class SharedContainerTest {
    @BeforeTest
    fun docker() = assumeTrue(dockerAvailable(), "sin Docker")

    @Test
    fun `the singleton starts once and gives a random host port`() {
        val pg = SharedPostgres.container
        assertEquals(pg.containerId, SharedPostgres.container.containerId)
        assertEquals(1, SharedPostgres.starts)
        val port = pg.getMappedPort(5432)
        assertTrue(":$port/" in pg.jdbcUrl, pg.jdbcUrl)              // la URL trae el puerto mapeado, no el 5432
        assertEquals(POSTGRES_IMAGE, pg.dockerImageName)
    }
}
