package com.example.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "measurement_logs")
data class MeasurementLogEntity(
    @PrimaryKey val id: String,
    val title: String,
    val activityName: String? = null,
    val objectName: String? = null,
    val dateEpochMillis: Long,
    val categoryId: String? = null,
    val notes: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "measurement_entries",
    foreignKeys = [
        ForeignKey(
            entity = MeasurementLogEntity::class,
            parentColumns = ["id"],
            childColumns = ["logId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["logId"])]
)
data class MeasurementEntryEntity(
    @PrimaryKey val id: String,
    val logId: String,
    val label: String,
    val value: Double,
    val unit: String,
    val notes: String? = null,
    val sortOrder: Int
)

data class MeasurementLogWithEntries(
    @Embedded val log: MeasurementLogEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "logId"
    )
    val entries: List<MeasurementEntryEntity>
) {
    val sortedEntries: List<MeasurementEntryEntity>
        get() = entries.sortedBy { it.sortOrder }
}

@Dao
interface MeasurementLogDao {
    @Transaction
    @Query("SELECT * FROM measurement_logs ORDER BY dateEpochMillis DESC, updatedAt DESC")
    fun observeAllLogsWithEntries(): Flow<List<MeasurementLogWithEntries>>

    @Transaction
    @Query("SELECT * FROM measurement_logs WHERE id = :logId")
    fun observeLogWithEntries(logId: String): Flow<MeasurementLogWithEntries?>

    @Transaction
    @Query("SELECT * FROM measurement_logs ORDER BY dateEpochMillis DESC, updatedAt DESC")
    suspend fun getAllLogsWithEntriesOnce(): List<MeasurementLogWithEntries>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: MeasurementLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<MeasurementLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<MeasurementEntryEntity>)

    @Query("DELETE FROM measurement_entries WHERE logId = :logId")
    suspend fun deleteEntriesForLog(logId: String)

    @Query("DELETE FROM measurement_logs WHERE id = :logId")
    suspend fun deleteLogById(logId: String)

    @Query("DELETE FROM measurement_entries")
    suspend fun deleteAllEntries()

    @Query("DELETE FROM measurement_logs")
    suspend fun deleteAllLogs()

    @Transaction
    suspend fun saveLogWithEntriesAtomically(
        log: MeasurementLogEntity,
        entries: List<MeasurementEntryEntity>
    ) {
        upsertLog(log)
        deleteEntriesForLog(log.id)
        if (entries.isNotEmpty()) {
            insertEntries(entries)
        }
    }
}
