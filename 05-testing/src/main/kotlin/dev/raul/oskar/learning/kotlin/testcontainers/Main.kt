package dev.raul.oskar.learning.kotlin.testcontainers

import dev.raul.oskar.learning.kotlin.cases.Money
import kotlin.time.measureTimedValue

/** `./gradlew -p 05-testing run -Plesson=testcontainers`: un PostgreSQL desechable, sin `docker compose` previo. */
fun main() {
    check(dockerAvailable()) { "Testcontainers necesita Docker" }
    val (pg, startup) = measureTimedValue { SharedPostgres.container }
    println("PostgreSQL ${pg.dockerImageName} arriba en $startup, en ${pg.jdbcUrl} (puerto del host aleatorio)")
    pg.connect().use { conn ->
        val repo = LedgerRepository(conn, PostgresLedger)
        repo.recreateSchema()
        repo.openAccount("ACC-00001234-82", Money.of("1000.00"))
        repo.openAccount("ACC-00005678-39", Money.of("250.00"))
        repo.transfer("k-1", "ACC-00001234-82", "ACC-00005678-39", Money.of("100.00"), "Pago")
        println("Saldos: ${repo.balance("ACC-00001234-82")} y ${repo.balance("ACC-00005678-39")}")
    }
    // El contenedor lo borra Ryuk cuando termina la JVM; stop() lo baja antes.
    pg.stop()
}
