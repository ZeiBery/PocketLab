package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction

@Database(
    entities = [CalculationHistoryEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PocketLabDatabase : RoomDatabase() {
    abstract fun historyDao(): CalculationHistoryDao
    abstract fun favoriteDao(): FavoriteDao

    suspend fun replaceAllDataAtomically(
        history: List<CalculationHistoryEntity>,
        favorites: List<FavoriteEntity>
    ) {
        withTransaction {
            historyDao().deleteAll()
            favoriteDao().deleteAll()
            if (history.isNotEmpty()) {
                historyDao().insertAll(history)
                historyDao().enforceFifoLimit(MAX_HISTORY_ENTRIES)
            }
            if (favorites.isNotEmpty()) {
                favoriteDao().insertAll(favorites)
            }
        }
    }

    companion object {
        const val MAX_HISTORY_ENTRIES = 200
        private const val DB_NAME = "pocketlab.db"

        @Volatile
        private var INSTANCE: PocketLabDatabase? = null

        fun getInstance(context: Context): PocketLabDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PocketLabDatabase::class.java,
                    DB_NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}
