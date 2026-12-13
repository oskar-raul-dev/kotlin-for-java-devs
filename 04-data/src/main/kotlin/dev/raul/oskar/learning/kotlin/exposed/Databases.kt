package dev.raul.oskar.learning.kotlin.exposed

import dev.raul.oskar.learning.kotlin.jdbc.DbConfig
import org.jetbrains.exposed.v1.jdbc.Database

// Exposed no tiene "dialectos" que uno escriba: los deduce de la URL JDBC. Las bases son las mismas de jdbc
// (docker/postgres y docker/mysql, con PG_URL/MYSQL_URL) y H2 en memoria para que las pruebas corran siempre.

/** H2 en memoria con nombre propio: `DB_CLOSE_DELAY=-1` la mantiene viva entre transacciones (si no, muere con la conexión). */
fun h2Database(name: String): Database = Database.connect("jdbc:h2:mem:$name;DB_CLOSE_DELAY=-1", driver = "org.h2.Driver")

/** `Database.connect` no abre nada todavía: guarda cómo conectarse. La primera `transaction { }` abre la conexión. */
fun DbConfig.exposed(): Database = Database.connect(url, user = user.orEmpty(), password = password.orEmpty())
