package dev.raul.oskar.learning.kotlin.shared

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import dev.raul.oskar.learning.kotlin.sqldelight.db.LocalDb
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin

actual fun platformEngine(): HttpClientEngine = Darwin.create()

/** En iOS, el driver nativo enlaza con el SQLite del sistema (`-lsqlite3`, lo agrega el plugin). */
fun openDatabase(name: String = "local.db"): SqlDriver = NativeSqliteDriver(LocalDb.Schema.synchronous(), name)
