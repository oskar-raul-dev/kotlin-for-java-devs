package dev.raul.oskar.learning.kotlin.androiddata

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {
    @Upsert
    suspend fun upsertAccount(account: AccountEntity)

    @Upsert
    suspend fun upsertMovements(movements: List<MovementEntity>)

    @Query("SELECT * FROM account WHERE id = :id")
    fun account(id: String): Flow<AccountEntity?>

    @Query("SELECT * FROM movement WHERE accountId = :accountId ORDER BY entryId")
    fun movements(accountId: String): Flow<List<MovementEntity>>

    @Query("SELECT COUNT(*) FROM movement WHERE accountId = :accountId")
    suspend fun count(accountId: String): Int

    /** Bloqueante a propósito: llamada desde el hilo principal, Room lanza (ver `RoomTest`). */
    @Query("SELECT COUNT(*) FROM movement")
    fun countBlocking(): Int
}
