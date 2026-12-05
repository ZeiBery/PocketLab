package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationHistoryDao {
    @Query("SELECT * FROM calculation_history ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<CalculationHistoryEntity>>

    @Query("SELECT * FROM calculation_history ORDER BY createdAt DESC, id DESC")
    suspend fun getAllOnce(): List<CalculationHistoryEntity>

    @Query("SELECT COUNT(*) FROM calculation_history")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CalculationHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CalculationHistoryEntity>)

    @Query("DELETE FROM calculation_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM calculation_history")
    suspend fun deleteAll()

    @Query(
        """
        DELETE FROM calculation_history 
        WHERE id NOT IN (
            SELECT id FROM calculation_history 
            ORDER BY createdAt DESC, id DESC 
            LIMIT :maxEntries
        )
        """
    )
    suspend fun enforceFifoLimit(maxEntries: Int = 200)

    @Transaction
    suspend fun insertWithFifoLimit(entity: CalculationHistoryEntity, maxEntries: Int = 200): Long {
        val id = insert(entity)
        enforceFifoLimit(maxEntries)
        return id
    }
}
