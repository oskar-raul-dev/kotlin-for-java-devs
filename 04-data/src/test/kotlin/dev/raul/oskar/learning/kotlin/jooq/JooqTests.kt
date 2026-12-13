package dev.raul.oskar.learning.kotlin.jooq

import java.util.UUID

/** H2 en memoria: corre siempre. */
class H2JooqTest : JooqContract() {
    override fun db() = JooqDb.h2("jooq-" + UUID.randomUUID())
}

/** Requiere docker/postgres/compose.yaml arriba; si no, SKIPPED. */
class PostgresJooqTest : JooqContract() {
    override fun db() = JooqDb.postgres()
}

/** Requiere docker/mysql/compose.yaml arriba; si no, SKIPPED. */
class MySqlJooqTest : JooqContract() {
    override fun db() = JooqDb.mysql()
}
