package dev.raul.oskar.learning.kotlin.shared

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import dev.raul.oskar.learning.kotlin.sqldelight.db.LocalDb
import kotlin.random.Random

/** En memoria y con nombre único: dos drivers en memoria con el mismo nombre comparten la base mientras están abiertos. */
actual suspend fun testDatabase(): LocalDb =
    localDb(NativeSqliteDriver(LocalDb.Schema.synchronous(), "test-${Random.nextLong()}.db", onConfiguration = { it.copy(inMemory = true) }))
