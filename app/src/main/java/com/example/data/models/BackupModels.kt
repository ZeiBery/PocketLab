package com.example.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CalculationFieldItem(
    val label: String,
    val value: String,
    val unit: String
)

@JsonClass(generateAdapter = true)
data class BackupHistoryItem(
    val id: Long = 0,
    val toolId: String,
    val toolName: String,
    val inputData: String,
    val resultData: String,
    val createdAt: Long,
    val notes: String? = null
)

@JsonClass(generateAdapter = true)
data class BackupFavoriteItem(
    val id: Long = 0,
    val itemType: String,
    val itemId: String,
    val createdAt: Long
)

@JsonClass(generateAdapter = true)
data class BackupMeasurementEntryItem(
    val id: String,
    val logId: String,
    val label: String,
    val value: Double,
    val unit: String,
    val notes: String? = null,
    val sortOrder: Int = 0
)

@JsonClass(generateAdapter = true)
data class BackupMeasurementLogItem(
    val id: String,
    val title: String,
    val activityName: String? = null,
    val objectName: String? = null,
    val dateEpochMillis: Long,
    val categoryId: String? = null,
    val notes: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val entries: List<BackupMeasurementEntryItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BackupPayload(
    val schemaVersion: Int,
    val exportedAt: String,
    val appVersion: String,
    val history: List<BackupHistoryItem>,
    val favorites: List<BackupFavoriteItem>,
    val measurementLogs: List<BackupMeasurementLogItem> = emptyList()
)
