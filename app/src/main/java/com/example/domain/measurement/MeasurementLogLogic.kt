package com.example.domain.measurement

import com.example.core.localization.AppLocale
import com.example.core.localization.tr
import com.example.core.validation.DomainResult
import com.example.core.validation.InputValidator
import com.example.data.local.MeasurementEntryEntity
import com.example.data.local.MeasurementLogEntity
import com.example.data.local.MeasurementLogWithEntries
import java.util.Locale
import java.util.UUID

enum class MeasurementSortOrder(val labelId: String, val labelEn: String) {
    NEWEST_FIRST("Terbaru", "Newest"),
    OLDEST_FIRST("Terlama", "Oldest")
}

data class MeasurementEntryDraft(
    val id: String = UUID.randomUUID().toString(),
    val label: String = "",
    val valueText: String = "",
    val unit: String = "",
    val notes: String = ""
)

data class EntryRowValidationError(
    val labelError: String? = null,
    val valueError: String? = null,
    val unitError: String? = null
) {
    val hasError: Boolean get() = labelError != null || valueError != null || unitError != null
}

data class MeasurementLogValidationErrors(
    val titleError: String? = null,
    val dateError: String? = null,
    val entryErrors: Map<String, EntryRowValidationError> = emptyMap()
) {
    val hasErrors: Boolean get() = titleError != null || dateError != null || entryErrors.values.any { it.hasError }
}

sealed class MeasurementLogValidationResult {
    data class Valid(
        val log: MeasurementLogEntity,
        val entries: List<MeasurementEntryEntity>
    ) : MeasurementLogValidationResult()

    data class Invalid(
        val errors: MeasurementLogValidationErrors
    ) : MeasurementLogValidationResult()
}

data class MeasurementGroupStats(
    val displayLabel: String,
    val unit: String,
    val count: Int,
    val mean: Double,
    val min: Double,
    val max: Double,
    val range: Double
)

object MeasurementLogValidator {

    fun validateAndBuild(
        existingLogId: String?,
        existingCreatedAt: Long?,
        title: String,
        activityName: String,
        objectName: String,
        dateEpochMillis: Long?,
        categoryId: String?,
        notes: String,
        entryDrafts: List<MeasurementEntryDraft>,
        locale: AppLocale,
        nowMillis: Long = System.currentTimeMillis()
    ): MeasurementLogValidationResult {
        val trimmedTitle = title.trim()
        val titleError = if (trimmedTitle.isEmpty()) {
            tr(locale, "Judul pengukuran wajib diisi.", "Measurement title is required.")
        } else null

        val dateError = if (dateEpochMillis == null || dateEpochMillis <= 0L) {
            tr(locale, "Tanggal pengukuran wajib valid.", "A valid measurement date is required.")
        } else null

        val rowErrors = LinkedHashMap<String, EntryRowValidationError>()
        val builtEntries = mutableListOf<MeasurementEntryEntity>()
        val resolvedLogId = existingLogId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()

        entryDrafts.forEachIndexed { index, draft ->
            val trimmedLabel = draft.label.trim()
            val trimmedUnit = draft.unit.trim()
            val labelErr = if (trimmedLabel.isEmpty()) {
                tr(locale, "Label parameter wajib diisi.", "Parameter label is required.")
            } else null

            val unitErr = if (trimmedUnit.isEmpty()) {
                tr(locale, "Satuan wajib diisi.", "Unit is required.")
            } else null

            val parsedValue = InputValidator.parseFiniteDouble(
                raw = draft.valueText,
                fieldLabel = tr(locale, "Nilai", "Value"),
                locale = locale
            )
            val valueErr = (parsedValue as? DomainResult.Error)?.message

            if (labelErr != null || valueErr != null || unitErr != null) {
                rowErrors[draft.id] = EntryRowValidationError(
                    labelError = labelErr,
                    valueError = valueErr,
                    unitError = unitErr
                )
            } else if (parsedValue is DomainResult.Success) {
                builtEntries.add(
                    MeasurementEntryEntity(
                        id = draft.id.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
                        logId = resolvedLogId,
                        label = trimmedLabel,
                        value = parsedValue.data,
                        unit = trimmedUnit,
                        notes = draft.notes.trim().takeIf { it.isNotEmpty() },
                        sortOrder = index
                    )
                )
            }
        }

        val errors = MeasurementLogValidationErrors(
            titleError = titleError,
            dateError = dateError,
            entryErrors = rowErrors
        )
        if (errors.hasErrors || dateEpochMillis == null) {
            return MeasurementLogValidationResult.Invalid(errors)
        }

        val log = MeasurementLogEntity(
            id = resolvedLogId,
            title = trimmedTitle,
            activityName = activityName.trim().takeIf { it.isNotEmpty() },
            objectName = objectName.trim().takeIf { it.isNotEmpty() },
            dateEpochMillis = dateEpochMillis,
            categoryId = categoryId?.takeIf { it.isNotBlank() },
            notes = notes.trim().takeIf { it.isNotEmpty() },
            createdAt = existingCreatedAt ?: nowMillis,
            updatedAt = nowMillis
        )
        return MeasurementLogValidationResult.Valid(log = log, entries = builtEntries)
    }
}

object MeasurementListFilter {
    /**
     * Filters strictly by log title and objectName (ignoring measurement row fields/notes),
     * and sorts by dateEpochMillis.
     */
    fun filterAndSort(
        logs: List<MeasurementLogWithEntries>,
        query: String,
        sortOrder: MeasurementSortOrder
    ): List<MeasurementLogWithEntries> {
        val q = query.trim().lowercase(Locale.ROOT)
        val filtered = if (q.isEmpty()) {
            logs
        } else {
            logs.filter { item ->
                item.log.title.lowercase(Locale.ROOT).contains(q) ||
                    (item.log.objectName?.lowercase(Locale.ROOT)?.contains(q) == true)
            }
        }
        return when (sortOrder) {
            MeasurementSortOrder.NEWEST_FIRST -> filtered.sortedWith(
                compareByDescending<MeasurementLogWithEntries> { it.log.dateEpochMillis }
                    .thenByDescending { it.log.updatedAt }
            )
            MeasurementSortOrder.OLDEST_FIRST -> filtered.sortedWith(
                compareBy<MeasurementLogWithEntries> { it.log.dateEpochMillis }
                    .thenBy { it.log.updatedAt }
            )
        }
    }
}

object MeasurementStatisticsCalculator {
    /**
     * Groups entries strictly by normalized parameter label + exact unit,
     * preserving full Double precision across Sum, Mean, Min, Max, and Range.
     * Never mixes differing parameters or differing units.
     */
    fun computeGroups(entries: List<MeasurementEntryEntity>): List<MeasurementGroupStats> {
        val finiteEntries = entries.filter { it.value.isFinite() }
        if (finiteEntries.isEmpty()) return emptyList()

        val groups = LinkedHashMap<Pair<String, String>, MutableList<MeasurementEntryEntity>>()
        finiteEntries.forEach { entry ->
            val key = entry.label.trim().lowercase(Locale.ROOT) to entry.unit.trim()
            groups.getOrPut(key) { mutableListOf() }.add(entry)
        }

        return groups.values.map { groupEntries ->
            val first = groupEntries.first()
            var sum = 0.0
            var minVal = first.value
            var maxVal = first.value
            groupEntries.forEach { item ->
                sum += item.value
                if (item.value < minVal) minVal = item.value
                if (item.value > maxVal) maxVal = item.value
            }
            val count = groupEntries.size
            val mean = sum / count.toDouble()
            val range = maxVal - minVal
            MeasurementGroupStats(
                displayLabel = first.label.trim(),
                unit = first.unit.trim(),
                count = count,
                mean = mean,
                min = minVal,
                max = maxVal,
                range = range
            )
        }
    }
}
