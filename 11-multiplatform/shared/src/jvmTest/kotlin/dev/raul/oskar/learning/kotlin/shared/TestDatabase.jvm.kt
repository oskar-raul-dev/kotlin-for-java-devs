package dev.raul.oskar.learning.kotlin.shared

import dev.raul.oskar.learning.kotlin.sqldelight.db.LocalDb

actual suspend fun testDatabase(): LocalDb = localDb(openDatabase())
