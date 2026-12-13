package dev.raul.oskar.learning.kotlin.shared

import dev.raul.oskar.learning.kotlin.sqldelight.db.LocalDb

/** En el navegador: el Web Worker de sql.js. Estas pruebas necesitan un navegador (no corren en el agregado). */
actual suspend fun testDatabase(): LocalDb {
    val driver = openDatabase()
    LocalDb.Schema.create(driver).await()
    return localDb(driver)
}
