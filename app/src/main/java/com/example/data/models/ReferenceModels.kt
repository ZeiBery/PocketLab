package com.example.data.models

import com.example.core.localization.AppLocale
import com.example.core.localization.tr
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.EngineeringField
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FormulaVariable(
    val symbol: String,
    val name_id: String,
    val name_en: String,
    val unit: String
) {
    fun name(locale: AppLocale): String = if (locale == AppLocale.ID) name_id else name_en
}

@JsonClass(generateAdapter = true)
data class FormulaItem(
    val id: String,
    val title_id: String,
    val title_en: String,
    val domain_id: String,
    val domain_en: String,
    val expression: String,
    val variables: List<FormulaVariable>,
    val explanation_id: String,
    val explanation_en: String,
    val relatedToolId: String? = null,
    val categoryId: String = "other",
    val difficulty: String = "beginner",
    val keywords_id: List<String> = emptyList(),
    val keywords_en: List<String> = emptyList(),
    val academicContext_id: String? = null,
    val academicContext_en: String? = null,
    val learningContentId: String? = null,
    val relatedFormulaIds: List<String> = emptyList()
) {
    fun title(locale: AppLocale): String = if (locale == AppLocale.ID) title_id else title_en
    fun domain(locale: AppLocale): String = if (locale == AppLocale.ID) domain_id else domain_en
    fun explanation(locale: AppLocale): String = if (locale == AppLocale.ID) explanation_id else explanation_en
    fun academicContext(locale: AppLocale): String? = if (locale == AppLocale.ID) academicContext_id else academicContext_en
    fun keywords(locale: AppLocale): List<String> = if (locale == AppLocale.ID) keywords_id else keywords_en
    fun engineeringField(): EngineeringField = EngineeringField.fromId(categoryId)
    fun difficultyLevel(): DifficultyLevel = DifficultyLevel.fromId(difficulty)
}

@JsonClass(generateAdapter = true)
data class LearningExample(
    val problem: String,
    val solutionSteps: List<String> = emptyList(),
    val answer: String
)

@JsonClass(generateAdapter = true)
data class LearningContentItem(
    val id: String,
    val formulaId: String,
    val toolId: String? = null,
    val categoryId: String = "other",
    val difficulty: String = "beginner",
    val title_id: String,
    val title_en: String,
    val concept_id: String,
    val concept_en: String,
    val whenToUse_id: String? = null,
    val whenToUse_en: String? = null,
    val formula: String,
    val variables: List<FormulaVariable> = emptyList(),
    val steps_id: List<String> = emptyList(),
    val steps_en: List<String> = emptyList(),
    val interpretation_id: String? = null,
    val interpretation_en: String? = null,
    val example_id: LearningExample? = null,
    val example_en: LearningExample? = null,
    val commonMistakes_id: List<String> = emptyList(),
    val commonMistakes_en: List<String> = emptyList(),
    val relatedToolIds: List<String> = emptyList(),
    val relatedFormulaIds: List<String> = emptyList()
) {
    fun title(locale: AppLocale): String = tr(locale, title_id, title_en)
    fun concept(locale: AppLocale): String = tr(locale, concept_id, concept_en)
    fun whenToUse(locale: AppLocale): String? = if (locale == AppLocale.ID) whenToUse_id else whenToUse_en
    fun steps(locale: AppLocale): List<String> = if (locale == AppLocale.ID) steps_id else steps_en
    fun interpretation(locale: AppLocale): String? = if (locale == AppLocale.ID) interpretation_id else interpretation_en
    fun example(locale: AppLocale): LearningExample? = if (locale == AppLocale.ID) example_id else example_en
    fun commonMistakes(locale: AppLocale): List<String> = if (locale == AppLocale.ID) commonMistakes_id else commonMistakes_en
    fun engineeringField(): EngineeringField = EngineeringField.fromId(categoryId)
    fun difficultyLevel(): DifficultyLevel = DifficultyLevel.fromId(difficulty)
}

@JsonClass(generateAdapter = true)
data class ComponentItem(
    val id: String,
    val name_id: String,
    val name_en: String,
    val category_id: String,
    val category_en: String,
    val symbolText: String,
    val description_id: String,
    val description_en: String,
    val keyParameters_id: List<String>,
    val keyParameters_en: List<String>,
    val usageNotes_id: String,
    val usageNotes_en: String,
    val relatedToolId: String? = null
) {
    fun name(locale: AppLocale): String = if (locale == AppLocale.ID) name_id else name_en
    fun category(locale: AppLocale): String = if (locale == AppLocale.ID) category_id else category_en
    fun description(locale: AppLocale): String = if (locale == AppLocale.ID) description_id else description_en
    fun keyParameters(locale: AppLocale): List<String> = if (locale == AppLocale.ID) keyParameters_id else keyParameters_en
    fun usageNotes(locale: AppLocale): String = if (locale == AppLocale.ID) usageNotes_id else usageNotes_en
}

@JsonClass(generateAdapter = true)
data class LearningSection(
    val heading_id: String,
    val heading_en: String,
    val body_id: String,
    val body_en: String
) {
    fun heading(locale: AppLocale): String = if (locale == AppLocale.ID) heading_id else heading_en
    fun body(locale: AppLocale): String = if (locale == AppLocale.ID) body_id else body_en
}

@JsonClass(generateAdapter = true)
data class LearningModuleItem(
    val id: String,
    val title_id: String,
    val title_en: String,
    val domain_id: String,
    val domain_en: String,
    val summary_id: String,
    val summary_en: String,
    val sections: List<LearningSection>,
    val relatedToolIds: List<String> = emptyList(),
    val relatedFormulaIds: List<String> = emptyList()
) {
    fun title(locale: AppLocale): String = if (locale == AppLocale.ID) title_id else title_en
    fun domain(locale: AppLocale): String = if (locale == AppLocale.ID) domain_id else domain_en
    fun summary(locale: AppLocale): String = if (locale == AppLocale.ID) summary_id else summary_en
}

@JsonClass(generateAdapter = true)
data class OsiLayerItem(
    val id: String,
    val layerNumber: Int,
    val name_id: String,
    val name_en: String,
    val pdu: String,
    val protocols: List<String>,
    val devices_id: List<String>,
    val devices_en: List<String>,
    val description_id: String,
    val description_en: String,
    val troubleshootingTip_id: String,
    val troubleshootingTip_en: String
) {
    fun name(locale: AppLocale): String = if (locale == AppLocale.ID) name_id else name_en
    fun devices(locale: AppLocale): List<String> = if (locale == AppLocale.ID) devices_id else devices_en
    fun description(locale: AppLocale): String = if (locale == AppLocale.ID) description_id else description_en
    fun troubleshootingTip(locale: AppLocale): String = if (locale == AppLocale.ID) troubleshootingTip_id else troubleshootingTip_en
}

@JsonClass(generateAdapter = true)
data class NetworkPortItem(
    val id: String,
    val port: Int,
    val protocol: String,
    val service: String,
    val category_id: String,
    val category_en: String,
    val description_id: String,
    val description_en: String
) {
    fun category(locale: AppLocale): String = if (locale == AppLocale.ID) category_id else category_en
    fun description(locale: AppLocale): String = if (locale == AppLocale.ID) description_id else description_en
}

@JsonClass(generateAdapter = true)
data class NetworkReferencesBundle(
    val osiLayers: List<OsiLayerItem>,
    val commonPorts: List<NetworkPortItem>
)
