package com.example

import android.app.Application
import com.example.data.local.PocketLabDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.repository.BackupRepository
import com.example.data.repository.FavoriteRepository
import com.example.data.repository.HistoryRepository
import com.example.data.repository.MeasurementLogRepository
import com.example.data.repository.ReferenceRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class PocketLabApplication : Application() {
    val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    val database: PocketLabDatabase by lazy {
        PocketLabDatabase.getInstance(this)
    }

    val userPreferences: UserPreferencesDataStore by lazy {
        UserPreferencesDataStore(this)
    }

    val historyRepository: HistoryRepository by lazy {
        HistoryRepository(database.historyDao(), moshi)
    }

    val favoriteRepository: FavoriteRepository by lazy {
        FavoriteRepository(database.favoriteDao())
    }

    val measurementLogRepository: MeasurementLogRepository by lazy {
        MeasurementLogRepository(database.measurementLogDao())
    }

    val backupRepository: BackupRepository by lazy {
        BackupRepository(database, moshi)
    }

    val referenceRepository: ReferenceRepository by lazy {
        ReferenceRepository(this, moshi)
    }
}
