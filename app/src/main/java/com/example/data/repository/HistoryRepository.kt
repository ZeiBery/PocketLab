package com.example.data.repository

import com.example.data.local.CalculationHistoryDao
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.PocketLabDatabase
import com.example.data.models.CalculationFieldItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class HistoryRepository(
    private val dao: CalculationHistoryDao,
    private val moshi: Moshi
) {
    private val fieldListType = Types.newParameterizedType(
        List::class.java,
        CalculationFieldItem::class.java
    )
    private val fieldListAdapter = moshi.adapter<List<CalculationFieldItem>>(fieldListType)

    val allHistory: Flow<List<CalculationHistoryEntity>> = dao.observeAll()
    val historyCount: Flow<Int> = dao.observeCount()

    suspend fun saveCalculation(
        toolId: String,
        toolName: String,
        inputs: List<CalculationFieldItem>,
        results: List<CalculationFieldItem>,
        notes: String? = null
    ) = withContext(Dispatchers.IO) {
        val inputJson = fieldListAdapter.toJson(inputs)
        val resultJson = fieldListAdapter.toJson(results)
        val entity = CalculationHistoryEntity(
            toolId = toolId,
            toolName = toolName,
            inputData = inputJson,
            resultData = resultJson,
            createdAt = System.currentTimeMillis(),
            notes = notes?.takeIf { it.isNotBlank() }
        )
        dao.insertWithFifoLimit(entity, PocketLabDatabase.MAX_HISTORY_ENTRIES)
    }

    suspend fun deleteById(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteById(id)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        dao.deleteAll()
    }

    fun parseFields(json: String): List<CalculationFieldItem> {
        return runCatching { fieldListAdapter.fromJson(json) ?: emptyList() }.getOrDefault(emptyList())
    }
}
