package dev.raul.oskar.learning.kotlin.r2dbc

import java.util.UUID

/** H2 en memoria: corre siempre, sin Docker. Una base por instancia (JUnit crea una por prueba). */
class H2R2dbcLedgerTest : R2dbcLedgerContract() {
    override val dialect = H2R2dbc
    private val name = "ledger-" + UUID.randomUUID()
    override fun config(): R2dbcConfig = h2Config(name)
}

/** Requiere docker/postgres/compose.yaml arriba; si no, SKIPPED. */
class PostgresR2dbcLedgerTest : R2dbcLedgerContract() {
    override val dialect = PostgresR2dbc
    override fun config(): R2dbcConfig = postgresR2dbcConfig
}

/** Requiere docker/mysql/compose.yaml arriba; si no, SKIPPED. */
class MySqlR2dbcLedgerTest : R2dbcLedgerContract() {
    override val dialect = MySqlR2dbc
    override fun config(): R2dbcConfig = mysqlR2dbcConfig
}
