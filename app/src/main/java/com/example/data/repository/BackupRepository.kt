package com.example.data.repository

import android.content.ContentResolver
import android.net.Uri
import com.example.core.localization.AppLocale
import com.example.core.localization.tr
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.MeasurementEntryEntity
import com.example.data.local.MeasurementLogEntity
import com.example.data.local.PocketLabDatabase
import com.example.data.models.BackupFavoriteItem
import com.example.data.models.BackupHistoryItem
import com.example.data.models.BackupMeasurementEntryItem
import com.example.data.models.BackupMeasurementLogItem
import com.example.data.models.BackupPayload
import com.example.data.models.CalculationFieldItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class BackupPreview(
    val payload: BackupPayload,
    val historyCount: Int,
    val favoritesCount: Int,
    val measurementLogsCount: Int = 0,
    val measurementEntriesCount: Int = 0,
    val exportedAt: String,
    val appVersion: String
) {
    val schemaVersion: Int get() = payload.schemaVersion
}

class BackupRepository(
    private val database: PocketLabDatabase,
    private val moshi: Moshi
) {
    private val payloadAdapter = moshi.adapter(BackupPayload::class.java).indent("  ")
    private val fieldListAdapter = moshi.adapter<List<CalculationFieldItem>>(
        Types.newParameterizedType(List::class.java, CalculationFieldItem::class.java)
    )

    suspend fun buildBackupJson(
        appVersion: String,
        locale: AppLocale = AppLocale.EN
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val historyEntities = database.historyDao().getAllOnce()
            val favoriteEntities = database.favoriteDao().getAllOnce()
            val logWithEntries = database.measurementLogDao().getAllLogsWithEntriesOnce()

            val payload = BackupPayload(
                schemaVersion = SUPPORTED_SCHEMA_VERSION,
                exportedAt = formatIso8601Utc(System.currentTimeMillis()),
                appVersion = appVersion,
                history = historyEntities.map {
                    BackupHistoryItem(
                        id = it.id,
                        toolId = it.toolId,
                        toolName = it.toolName,
                        inputData = it.inputData,
                        resultData = it.resultData,
                        createdAt = it.createdAt,
                        notes = it.notes
                    )
                },
                favorites = favoriteEntities.map {
                    BackupFavoriteItem(
                        id = it.id,
                        itemType = it.itemType,
                        itemId = it.itemId,
                        createdAt = it.createdAt
                    )
                },
                measurementLogs = logWithEntries.map { bundle ->
                    val log = bundle.log
                    BackupMeasurementLogItem(
                        id = log.id,
                        title = log.title,
                        activityName = log.activityName,
                        objectName = log.objectName,
                        dateEpochMillis = log.dateEpochMillis,
                        categoryId = log.categoryId,
                        notes = log.notes,
                        createdAt = log.createdAt,
                        updatedAt = log.updatedAt,
                        entries = bundle.sortedEntries.map { e ->
                            BackupMeasurementEntryItem(
                                id = e.id,
                                logId = e.logId,
                                label = e.label,
                                value = e.value,
                                unit = e.unit,
                                notes = e.notes,
                                sortOrder = e.sortOrder
                            )
                        }
                    )
                }
            )

            val json = payloadAdapter.toJson(payload)
            val byteSize = json.toByteArray(StandardCharsets.UTF_8).size
            if (byteSize > MAX_BACKUP_BYTES) {
                throw IllegalStateException(
                    tr(
                        locale,
                        "Ukuran berkas backup melebihi batas maksimum 5 MB.",
                        "Backup file exceeds the 5 MB maximum limit."
                    )
                )
            }
            json
        }
    }

    suspend fun exportToUri(
        contentResolver: ContentResolver,
        uri: Uri,
        appVersion: String,
        locale: AppLocale = AppLocale.EN
    ): Result<String> = withContext(Dispatchers.IO) {
        buildBackupJson(appVersion, locale).mapCatching { json ->
            val outputStream = contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException(
                    tr(
                        locale,
                        "Tidak dapat membuka berkas tujuan untuk menyimpan backup.",
                        "Unable to open destination file for writing."
                    )
                )
            outputStream.use { stream ->
                stream.write(json.toByteArray(StandardCharsets.UTF_8))
                stream.flush()
            }
            json
        }
    }

    suspend fun readAndValidateFromUri(
        contentResolver: ContentResolver,
        uri: Uri,
        locale: AppLocale = AppLocale.EN
    ): Result<BackupPreview> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = contentResolver.openInputStream(uri)?.use { input ->
                val buffer = ByteArrayOutputStream()
                val chunk = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = input.read(chunk)
                    if (read == -1) break
                    total += read
                    if (total > MAX_BACKUP_BYTES) {
                        throw IllegalArgumentException(
                            tr(
                                locale,
                                "Ukuran berkas backup melebihi batas 5 MB dan tidak dapat dipulihkan.",
                                "Backup file exceeds the 5 MB limit and cannot be restored."
                            )
                        )
                    }
                    buffer.write(chunk, 0, read)
                }
                buffer.toByteArray()
            } ?: throw IllegalStateException(
                tr(
                    locale,
                    "Tidak dapat membaca berkas backup yang dipilih.",
                    "Unable to read the selected backup file."
                )
            )

            parseAndValidateBackupBytes(bytes, locale).getOrThrow()
        }
    }

    fun parseAndValidateBackupBytes(
        bytes: ByteArray,
        locale: AppLocale = AppLocale.EN
    ): Result<BackupPreview> {
        return runCatching {
            if (bytes.size > MAX_BACKUP_BYTES) {
                throw IllegalArgumentException(
                    tr(
                        locale,
                        "Berkas backup melebihi batas 5 MB (${bytes.size} byte).",
                        "Backup file exceeds the 5 MB limit (${bytes.size} bytes)."
                    )
                )
            }
            if (bytes.isEmpty()) {
                throw IllegalArgumentException(
                    tr(locale, "Berkas backup kosong.", "Backup file is empty.")
                )
            }

            val jsonText = bytes.toString(StandardCharsets.UTF_8)
            val payload = runCatching { payloadAdapter.fromJson(jsonText) }
                .getOrElse {
                    throw IllegalArgumentException(
                        tr(
                            locale,
                            "Format JSON tidak valid: ${it.message}",
                            "Invalid JSON format: ${it.message}"
                        )
                    )
                }
                ?: throw IllegalArgumentException(
                    tr(
                        locale,
                        "Data JSON backup tidak dapat dibaca.",
                        "Backup JSON could not be parsed."
                    )
                )

            if (payload.schemaVersion !in MIN_SUPPORTED_SCHEMA_VERSION..SUPPORTED_SCHEMA_VERSION) {
                throw IllegalArgumentException(
                    tr(
                        locale,
                        "Versi skema backup (${payload.schemaVersion}) tidak didukung. Didukung versi $MIN_SUPPORTED_SCHEMA_VERSION–$SUPPORTED_SCHEMA_VERSION.",
                        "Unsupported backup schemaVersion (${payload.schemaVersion}). Supported versions: $MIN_SUPPORTED_SCHEMA_VERSION–$SUPPORTED_SCHEMA_VERSION."
                    )
                )
            }

            payload.history.forEachIndexed { index, item ->
                if (item.toolId.isBlank() || item.toolName.isBlank()) {
                    throw IllegalArgumentException(
                        tr(
                            locale,
                            "Entri riwayat #${index + 1} tidak memiliki toolId atau toolName.",
                            "History entry #${index + 1} is missing toolId or toolName."
                        )
                    )
                }
                val parsedInputs = runCatching { fieldListAdapter.fromJson(item.inputData) }.getOrNull()
                val parsedResults = runCatching { fieldListAdapter.fromJson(item.resultData) }.getOrNull()
                if (parsedInputs == null || parsedResults == null) {
                    throw IllegalArgumentException(
                        tr(
                            locale,
                            "Entri riwayat #${index + 1} memiliki format JSON inputData atau resultData yang rusak.",
                            "History entry #${index + 1} has malformed inputData or resultData JSON."
                        )
                    )
                }
            }

            payload.favorites.forEachIndexed { index, fav ->
                if (fav.itemType !in FavoriteItemTypes.ALL || fav.itemId.isBlank()) {
                    throw IllegalArgumentException(
                        tr(
                            locale,
                            "Entri favorit #${index + 1} memiliki itemType tidak valid atau itemId kosong.",
                            "Favorite entry #${index + 1} has invalid itemType or empty itemId."
                        )
                    )
                }
            }

            val seenLogIds = HashSet<String>()
            val seenEntryIds = HashSet<String>()
            var totalEntries = 0
            payload.measurementLogs.forEachIndexed { logIdx, log ->
                if (log.id.isBlank() || log.title.isBlank()) {
                    throw IllegalArgumentException(
                        tr(
                            locale,
                            "Log pengukuran #${logIdx + 1} tidak memiliki ID atau judul yang valid.",
                            "Measurement log #${logIdx + 1} is missing a valid ID or title."
                        )
                    )
                }
                if (!seenLogIds.add(log.id)) {
                    throw IllegalArgumentException(
                        tr(
                            locale,
                            "Ditemukan ID log pengukuran duplikat: ${log.id}.",
                            "Duplicate measurement log ID found: ${log.id}."
                        )
                    )
                }
                log.entries.forEachIndexed { entryIdx, entry ->
                    if (entry.id.isBlank() || entry.label.isBlank() || entry.unit.isBlank()) {
                        throw IllegalArgumentException(
                            tr(
                                locale,
                                "Baris pengukuran #${entryIdx + 1} pada log '${log.title}' tidak lengkap.",
                                "Measurement entry #${entryIdx + 1} in log '${log.title}' is incomplete."
                            )
                        )
                    }
                    if (entry.logId != log.id) {
                        throw IllegalArgumentException(
                            tr(
                                locale,
                                "Baris pengukuran '${entry.label}' memiliki relasi parent log yang tidak cocok.",
                                "Measurement entry '${entry.label}' has a mismatched parent logId."
                            )
                        )
                    }
                    if (!entry.value.isFinite()) {
                        throw IllegalArgumentException(
                            tr(
                                locale,
                                "Baris pengukuran '${entry.label}' memiliki nilai numerik tidak valid.",
                                "Measurement entry '${entry.label}' has a non-finite numeric value."
                            )
                        )
                    }
                    if (!seenEntryIds.add(entry.id)) {
                        throw IllegalArgumentException(
                            tr(
                                locale,
                                "Ditemukan ID baris pengukuran duplikat: ${entry.id}.",
                                "Duplicate measurement entry ID found: ${entry.id}."
                            )
                        )
                    }
                    totalEntries++
                }
            }

            BackupPreview(
                payload = payload,
                historyCount = payload.history.size.coerceAtMost(PocketLabDatabase.MAX_HISTORY_ENTRIES),
                favoritesCount = payload.favorites.distinctBy { it.itemType to it.itemId }.size,
                measurementLogsCount = payload.measurementLogs.size,
                measurementEntriesCount = totalEntries,
                exportedAt = payload.exportedAt,
                appVersion = payload.appVersion
            )
        }
    }

    suspend fun restoreAtomically(preview: BackupPreview): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val historyEntities = preview.payload.history
                .sortedByDescending { it.createdAt }
                .take(PocketLabDatabase.MAX_HISTORY_ENTRIES)
                .map {
                    CalculationHistoryEntity(
                        id = 0,
                        toolId = it.toolId,
                        toolName = it.toolName,
                        inputData = it.inputData,
                        resultData = it.resultData,
                        createdAt = it.createdAt,
                        notes = it.notes
                    )
                }

            val favoriteEntities = preview.payload.favorites
                .distinctBy { it.itemType to it.itemId }
                .map {
                    FavoriteEntity(
                        id = 0,
                        itemType = it.itemType,
                        itemId = it.itemId,
                        createdAt = it.createdAt
                    )
                }

            val logEntities = preview.payload.measurementLogs.map { log ->
                MeasurementLogEntity(
                    id = log.id,
                    title = log.title.trim(),
                    activityName = log.activityName?.trim()?.takeIf { it.isNotEmpty() },
                    objectName = log.objectName?.trim()?.takeIf { it.isNotEmpty() },
                    dateEpochMillis = log.dateEpochMillis,
                    categoryId = log.categoryId?.trim()?.takeIf { it.isNotEmpty() },
                    notes = log.notes?.trim()?.takeIf { it.isNotEmpty() },
                    createdAt = log.createdAt,
                    updatedAt = log.updatedAt
                )
            }

            val validLogIds = logEntities.map { it.id }.toSet()
            val entryEntities = preview.payload.measurementLogs.flatMap { log ->
                log.entries.mapIndexedNotNull { idx, entry ->
                    if (entry.logId != log.id || log.id !in validLogIds || !entry.value.isFinite()) {
                        null
                    } else {
                        MeasurementEntryEntity(
                            id = entry.id,
                            logId = log.id,
                            label = entry.label.trim(),
                            value = entry.value,
                            unit = entry.unit.trim(),
                            notes = entry.notes?.trim()?.takeIf { it.isNotEmpty() },
                            sortOrder = if (entry.sortOrder >= 0) entry.sortOrder else idx
                        )
                    }
                }
            }

            database.replaceAllDataAtomically(
                history = historyEntities,
                favorites = favoriteEntities,
                measurementLogs = logEntities,
                measurementEntries = entryEntities
            )
        }
    }

    companion object {
        const val MAX_BACKUP_BYTES = 5 * 1024 * 1024 // 5 MB
        const val MIN_SUPPORTED_SCHEMA_VERSION = 1
        const val SUPPORTED_SCHEMA_VERSION = 2

        fun formatIso8601Utc(epochMillis: Long): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            return sdf.format(Date(epochMillis))
        }
    }
}
