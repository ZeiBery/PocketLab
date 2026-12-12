package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CalculationHistoryEntity::class,
        FavoriteEntity::class,
        MeasurementLogEntity::class,
        MeasurementEntryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PocketLabDatabase : RoomDatabase() {
    abstract fun historyDao(): CalculationHistoryDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun measurementLogDao(): MeasurementLogDao

    suspend fun replaceAllDataAtomically(
        history: List<CalculationHistoryEntity>,
        favorites: List<FavoriteEntity>,
        measurementLogs: List<MeasurementLogEntity> = emptyList(),
        measurementEntries: List<MeasurementEntryEntity> = emptyList()
    ) {
        withTransaction {
            historyDao().deleteAll()
            favoriteDao().deleteAll()
            measurementLogDao().deleteAllEntries()
            measurementLogDao().deleteAllLogs()

            if (history.isNotEmpty()) {
                historyDao().insertAll(history)
                historyDao().enforceFifoLimit(MAX_HISTORY_ENTRIES)
            }
            if (favorites.isNotEmpty()) {
                favoriteDao().insertAll(favorites)
            }
            if (measurementLogs.isNotEmpty()) {
                measurementLogDao().insertLogs(measurementLogs)
                if (measurementEntries.isNotEmpty()) {
                    measurementLogDao().insertEntries(measurementEntries)
                }
            }
        }
    }

    companion object {
        const val MAX_HISTORY_ENTRIES = 200
        private const val DB_NAME = "pocketlab.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `measurement_logs` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `activityName` TEXT,
                        `objectName` TEXT,
                        `dateEpochMillis` INTEGER NOT NULL,
                        `categoryId` TEXT,
                        `notes` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `measurement_entries` (
                        `id` TEXT NOT NULL,
                        `logId` TEXT NOT NULL,
                        `label` TEXT NOT NULL,
                        `value` REAL NOT NULL,
                        `unit` TEXT NOT NULL,
                        `notes` TEXT,
                        `sortOrder` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`logId`) REFERENCES `measurement_logs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_measurement_entries_logId` ON `measurement_entries` (`logId`)"
                )
            }
        }

        @Volatile
        private var INSTANCE: PocketLabDatabase? = null

        fun getInstance(context: Context): PocketLabDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PocketLabDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
