package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites ORDER BY createdAt DESC, id DESC")
    suspend fun getAllOnce(): List<FavoriteEntity>

    @Query("SELECT COUNT(*) FROM favorites")
    fun observeCount(): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE itemType = :itemType AND itemId = :itemId)")
    fun observeIsFavorite(itemType: String, itemId: String): Flow<Boolean>

    @Query("SELECT * FROM favorites WHERE itemType = :itemType AND itemId = :itemId LIMIT 1")
    suspend fun findByTypeAndId(itemType: String, itemId: String): FavoriteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FavoriteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<FavoriteEntity>)

    @Query("DELETE FROM favorites WHERE itemType = :itemType AND itemId = :itemId")
    suspend fun deleteByTypeAndId(itemType: String, itemId: String)

    @Query("DELETE FROM favorites")
    suspend fun deleteAll()
}
