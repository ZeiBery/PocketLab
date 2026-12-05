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
data class BackupPayload(
    val schemaVersion: Int,
    val exportedAt: String,
    val appVersion: String,
    val history: List<BackupHistoryItem>,
    val favorites: List<BackupFavoriteItem>
)
