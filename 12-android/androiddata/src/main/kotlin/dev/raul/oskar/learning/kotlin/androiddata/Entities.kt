package dev.raul.oskar.learning.kotlin.androiddata

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Un movimiento guardado en el teléfono. Los montos van en centavos: SQLite no tiene decimal exacto. */
@Entity(tableName = "movement", primaryKeys = ["entryId", "accountId"])
data class MovementEntity(
    val entryId: Long,
    val accountId: String,
    val description: String,
    val direction: String,
    val amountCents: Long,
    /** Versión 2 del esquema: la fecha del asiento (ISO-8601), nula en las filas que venían de la versión 1. */
    val bookedOn: String? = null,
)

@Entity(tableName = "account")
data class AccountEntity(
    @PrimaryKey val id: String,
    val owner: String,
    val balanceCents: Long,
)
