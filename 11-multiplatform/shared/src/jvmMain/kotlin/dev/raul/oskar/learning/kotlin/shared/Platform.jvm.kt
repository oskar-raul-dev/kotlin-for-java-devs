package dev.raul.oskar.learning.kotlin.shared

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.raul.oskar.learning.kotlin.sqldelight.db.LocalDb
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import java.util.Properties

actual fun platformEngine(): HttpClientEngine = CIO.create()

/**
 * SQLite en memoria (o en archivo con otra URL). Con generateAsync, el esquema es asíncrono: a un driver síncrono se le
 * pasa `LocalDb.Schema.synchronous()`.
 */
fun openDatabase(url: String = JdbcSqliteDriver.IN_MEMORY): SqlDriver =
    JdbcSqliteDriver(url, Properties().apply { put("foreign_keys", "true") }, LocalDb.Schema.synchronous())
