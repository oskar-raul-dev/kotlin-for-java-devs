package dev.raul.oskar.learning.kotlin.shared

import android.content.Context
import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.raul.oskar.learning.kotlin.sqldelight.db.LocalDb
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp

actual fun platformEngine(): HttpClientEngine = OkHttp.create()

/** En Android la base necesita un `Context` (la crea la app, no el módulo compartido). */
fun openDatabase(context: Context): SqlDriver = AndroidSqliteDriver(LocalDb.Schema.synchronous(), context, "local.db")
