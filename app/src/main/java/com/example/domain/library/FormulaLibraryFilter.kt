package com.example.domain.library

import com.example.core.localization.AppLocale
import com.example.data.models.FormulaItem
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.EngineeringField
import com.example.domain.model.ToolCatalog

enum class CalculatorAvailabilityFilter(val labelId: String, val labelEn: String) {
    ALL("Semua", "All"),
    WITH_CALCULATOR("Ada Kalkulator", "With Calculator"),
    REFERENCE_ONLY("Referensi Saja", "Reference Only")
}

object FormulaLibraryFilter {

    fun filter(
        formulas: List<FormulaItem>,
        query: String,
        selectedField: EngineeringField? = null,
        selectedDifficulty: DifficultyLevel? = null,
        availability: CalculatorAvailabilityFilter = CalculatorAvailabilityFilter.ALL,
        locale: AppLocale = AppLocale.ID
    ): List<FormulaItem> {
        val q = query.trim().lowercase()
        return formulas.filter { item ->
            val matchesField = selectedField == null || item.engineeringField() == selectedField
            val matchesDifficulty = selectedDifficulty == null || item.difficultyLevel() == selectedDifficulty

            val hasValidTool = item.relatedToolId?.let { ToolCatalog.findById(it) != null } == true
            val matchesAvailability = when (availability) {
                CalculatorAvailabilityFilter.ALL -> true
                CalculatorAvailabilityFilter.WITH_CALCULATOR -> hasValidTool
                CalculatorAvailabilityFilter.REFERENCE_ONLY -> !hasValidTool
            }

            val matchesQuery = if (q.isEmpty()) {
                true
            } else {
                val field = item.engineeringField()
                item.title_id.lowercase().contains(q) ||
                    item.title_en.lowercase().contains(q) ||
                    item.domain_id.lowercase().contains(q) ||
                    item.domain_en.lowercase().contains(q) ||
                    field.labelId.lowercase().contains(q) ||
                    field.labelEn.lowercase().contains(q) ||
                    item.expression.lowercase().contains(q) ||
                    item.explanation_id.lowercase().contains(q) ||
                    item.explanation_en.lowercase().contains(q) ||
                    item.keywords_id.any { it.lowercase().contains(q) } ||
                    item.keywords_en.any { it.lowercase().contains(q) } ||
                    item.variables.any { v ->
                        v.symbol.lowercase().contains(q) ||
                            v.name_id.lowercase().contains(q) ||
                            v.name_en.lowercase().contains(q)
                    }
            }

            matchesField && matchesDifficulty && matchesAvailability && matchesQuery
        }.sortedWith(
            compareBy<FormulaItem> { it.difficultyLevel().ordinal }
                .thenBy { it.title(locale).lowercase() }
        )
    }
}
