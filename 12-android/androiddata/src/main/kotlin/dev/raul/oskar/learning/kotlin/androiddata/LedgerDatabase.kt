package dev.raul.oskar.learning.kotlin.androiddata

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * La base local. `version = 2`: la 1 no tenía `movement.bookedOn`. Cada versión queda exportada en `schemas/` (va al
 * repo) y [MIGRATION_1_2] lleva los datos de una a otra. Subir la versión sin migración hace fallar la apertura (o borra
 * todo, si se pide `fallbackToDestructiveMigration`).
 */
@Database(entities = [AccountEntity::class, MovementEntity::class], version = 2)
abstract class LedgerDatabase : RoomDatabase() {
    abstract fun ledger(): LedgerDao

    companion object {
        fun inMemory(context: Context): LedgerDatabase =
            Room.inMemoryDatabaseBuilder(context, LedgerDatabase::class.java).build()

        fun onDisk(context: Context, name: String = "ledger.db"): LedgerDatabase =
            Room.databaseBuilder(context, LedgerDatabase::class.java, name).addMigrations(MIGRATION_1_2).build()
    }
}

/** De la 1 a la 2: una columna nueva, nula. Las filas viejas conservan todo lo demás. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE movement ADD COLUMN bookedOn TEXT")
    }
}
