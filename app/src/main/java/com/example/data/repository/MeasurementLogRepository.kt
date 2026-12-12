package com.example.data.repository

import com.example.data.local.MeasurementEntryEntity
import com.example.data.local.MeasurementLogDao
import com.example.data.local.MeasurementLogEntity
import com.example.data.local.MeasurementLogWithEntries
import kotlinx.coroutines.flow.Flow

class MeasurementLogRepository(
    private val dao: MeasurementLogDao
) {
    val allLogs: Flow<List<MeasurementLogWithEntries>> = dao.observeAllLogsWithEntries()

    fun observeLog(logId: String): Flow<MeasurementLogWithEntries?> = dao.observeLogWithEntries(logId)

    suspend fun saveLog(
        log: MeasurementLogEntity,
        entries: List<MeasurementEntryEntity>
    ) {
        dao.saveLogWithEntriesAtomically(log, entries)
    }

    suspend fun deleteLog(logId: String) {
        dao.deleteLogById(logId)
    }
}
