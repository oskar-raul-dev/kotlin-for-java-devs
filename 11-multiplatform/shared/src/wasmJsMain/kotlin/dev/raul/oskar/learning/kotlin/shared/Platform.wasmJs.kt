package dev.raul.oskar.learning.kotlin.shared

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.worker.createDefaultWebWorkerDriver
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.js.Js

actual fun platformEngine(): HttpClientEngine = Js.create()

/**
 * En el navegador, SQLite (sql.js) corre en un Web Worker y el driver solo es asíncrono: por eso el build pide
 * `generateAsync`. El esquema se crea aparte, con `LocalDb.Schema.awaitCreate(driver)`.
 */
fun openDatabase(): SqlDriver = createDefaultWebWorkerDriver()
