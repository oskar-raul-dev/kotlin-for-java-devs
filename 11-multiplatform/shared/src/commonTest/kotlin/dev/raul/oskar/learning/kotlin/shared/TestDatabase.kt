package dev.raul.oskar.learning.kotlin.shared

import dev.raul.oskar.learning.kotlin.sqldelight.db.LocalDb

/** Una base nueva y vacía por prueba, con el driver de cada plataforma (el `actual` está en jvmTest, iosTest…). */
expect suspend fun testDatabase(): LocalDb
