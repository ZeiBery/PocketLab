package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MeasurementEntryEntity
import com.example.data.local.MeasurementLogEntity
import com.example.data.local.PocketLabDatabase
import com.example.data.models.CalculationFieldItem
import com.example.data.repository.BackupRepository
import com.example.data.repository.FavoriteItemTypes
import com.example.data.repository.FavoriteRepository
import com.example.data.repository.HistoryRepository
import com.example.data.repository.MeasurementLogRepository
import com.example.data.repository.ReferenceRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.nio.charset.StandardCharsets

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PocketLabPersistenceAndBackupTest {

    private lateinit var database: PocketLabDatabase
    private lateinit var moshi: Moshi
    private lateinit var historyRepo: HistoryRepository
    private lateinit var favoriteRepo: FavoriteRepository
    private lateinit var measurementLogRepo: MeasurementLogRepository
    private lateinit var backupRepo: BackupRepository
    private lateinit var referenceRepo: ReferenceRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, PocketLabDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        historyRepo = HistoryRepository(database.historyDao(), moshi)
        favoriteRepo = FavoriteRepository(database.favoriteDao())
        measurementLogRepo = MeasurementLogRepository(database.measurementLogDao())
        backupRepo = BackupRepository(database, moshi)
        referenceRepo = ReferenceRepository(context, moshi)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `TC-DATA-002 FIFO enforces 200 entry limit`() = runTest {
        for (i in 1..205) {
            historyRepo.saveCalculation(
                toolId = "calc_ohms_law",
                toolName = "Ohm's Law #$i",
                inputs = listOf(CalculationFieldItem("I", "$i", "A")),
                results = listOf(CalculationFieldItem("V", "${i * 5}", "V"))
            )
        }
        val stored = historyRepo.allHistory.first()
        assertEquals(200, stored.size)
        // Oldest 5 (#1..#5) should be evicted; newest (#205) and #6 remain
        assertTrue(stored.any { it.toolName == "Ohm's Law #205" })
        assertTrue(stored.none { it.toolName == "Ohm's Law #1" })
    }

    @Test
    fun `TC-DATA-003 clearAll deletes all history`() = runTest {
        historyRepo.saveCalculation(
            toolId = "calc_ohms_law",
            toolName = "Ohm's Law",
            inputs = listOf(CalculationFieldItem("I", "2", "A")),
            results = listOf(CalculationFieldItem("V", "10", "V"))
        )
        assertEquals(1, historyRepo.allHistory.first().size)
        historyRepo.clearAll()
        assertEquals(0, historyRepo.allHistory.first().size)
    }

    @Test
    fun `TC-BACKUP-001 and TC-BACKUP-002 full backup JSON roundtrip and replace restore`() = runTest {
        historyRepo.saveCalculation(
            toolId = "calc_ohms_law",
            toolName = "Ohm's Law Calculator",
            inputs = listOf(
                CalculationFieldItem("Current (I)", "2", "A"),
                CalculationFieldItem("Resistance (R)", "5", "Ω")
            ),
            results = listOf(CalculationFieldItem("Voltage (V)", "10", "V"))
        )
        favoriteRepo.toggleFavorite(FavoriteItemTypes.TOOL, "calc_ohms_law")
        val log = MeasurementLogEntity(
            id = "log_1",
            title = "Weld Bead Width Check",
            activityName = "SMAW Practice",
            objectName = "Carbon Steel Plate",
            dateEpochMillis = 1796482800000L,
            categoryId = "welding",
            notes = null,
            createdAt = 1796482800000L,
            updatedAt = 1796482800000L
        )
        val entry = MeasurementEntryEntity(
            id = "entry_1",
            logId = "log_1",
            label = "Weld Length",
            value = 150.5,
            unit = "mm",
            notes = null,
            sortOrder = 0
        )
        measurementLogRepo.saveLog(log, listOf(entry))

        val json = backupRepo.buildBackupJson("1.2.0").getOrThrow()
        assertTrue(json.contains("\"schemaVersion\": 2"))
        assertTrue(json.contains("\"appVersion\": \"1.2.0\""))

        // Clear local data and restore
        historyRepo.clearAll()
        favoriteRepo.removeFavorite(FavoriteItemTypes.TOOL, "calc_ohms_law")
        measurementLogRepo.deleteLog("log_1")
        assertEquals(0, historyRepo.allHistory.first().size)
        assertEquals(0, measurementLogRepo.allLogs.first().size)

        val preview = backupRepo.parseAndValidateBackupBytes(json.toByteArray(StandardCharsets.UTF_8)).getOrThrow()
        assertEquals(1, preview.historyCount)
        assertEquals(1, preview.favoritesCount)
        assertEquals(1, preview.measurementLogsCount)
        assertEquals(1, preview.measurementEntriesCount)

        backupRepo.restoreAtomically(preview).getOrThrow()
        assertEquals(1, historyRepo.allHistory.first().size)
        assertEquals(1, favoriteRepo.allFavorites.first().size)
        val restoredLogs = measurementLogRepo.allLogs.first()
        assertEquals(1, restoredLogs.size)
        assertEquals("Weld Bead Width Check", restoredLogs.first().log.title)
        assertEquals(1, restoredLogs.first().entries.size)
    }

    @Test
    fun `TC-BACKUP-003 malformed JSON, unsupported schemaVersion, and over 5MB are rejected`() {
        val malformed = "{ not valid json".toByteArray(StandardCharsets.UTF_8)
        assertTrue(backupRepo.parseAndValidateBackupBytes(malformed).isFailure)

        val wrongSchema = """{"schemaVersion": 99, "exportedAt": "2026-01-01T00:00:00Z", "appVersion": "1.0.0", "history": [], "favorites": []}"""
            .toByteArray(StandardCharsets.UTF_8)
        assertTrue(backupRepo.parseAndValidateBackupBytes(wrongSchema).isFailure)

        val oversized = ByteArray(BackupRepository.MAX_BACKUP_BYTES + 1) { ' '.code.toByte() }
        assertTrue(backupRepo.parseAndValidateBackupBytes(oversized).isFailure)
    }

    @Test
    fun `ReferenceRepository loads all bundled offline JSON assets`() = runTest {
        val content = referenceRepo.loadAll().getOrThrow()
        assertTrue(content.formulas.isNotEmpty())
        assertTrue(content.components.isNotEmpty())
        assertTrue(content.learningModules.isNotEmpty())
        assertTrue(content.learningContents.isNotEmpty())
        assertEquals(7, content.osiLayers.size)
        assertTrue(content.commonPorts.isNotEmpty())
    }
}
