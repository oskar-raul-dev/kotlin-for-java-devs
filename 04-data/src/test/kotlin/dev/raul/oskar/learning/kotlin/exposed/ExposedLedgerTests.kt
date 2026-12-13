package dev.raul.oskar.learning.kotlin.exposed

import dev.raul.oskar.learning.kotlin.jdbc.mysql.mysqlConfig
import dev.raul.oskar.learning.kotlin.jdbc.postgres.postgresConfig
import org.jetbrains.exposed.v1.jdbc.Database
import java.util.UUID

/** H2 en memoria: corre siempre. Una base por prueba (JUnit crea una instancia por método). */
class H2ExposedLedgerTest : ExposedLedgerContract() {
    override fun database(): Database = h2Database("exposed-" + UUID.randomUUID())
}

/** Requiere docker/postgres/compose.yaml arriba; si no, SKIPPED. */
class PostgresExposedLedgerTest : ExposedLedgerContract() {
    override fun database(): Database? = postgresConfig.takeIf { it.isReachable() }?.exposed()
}

/** Requiere docker/mysql/compose.yaml arriba; si no, SKIPPED. */
class MySqlExposedLedgerTest : ExposedLedgerContract() {
    override fun database(): Database? = mysqlConfig.takeIf { it.isReachable() }?.exposed()
}
