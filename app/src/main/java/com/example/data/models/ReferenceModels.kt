package com.example.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FormulaVariable(
    val symbol: String,
    val name: String,
    val unit: String
)

@JsonClass(generateAdapter = true)
data class FormulaItem(
    val id: String,
    val title: String,
    val domain: String,
    val expression: String,
    val variables: List<FormulaVariable>,
    val explanation: String,
    val relatedToolId: String? = null
)

@JsonClass(generateAdapter = true)
data class ComponentItem(
    val id: String,
    val name: String,
    val category: String,
    val symbolText: String,
    val description: String,
    val keyParameters: List<String>,
    val usageNotes: String,
    val relatedToolId: String? = null
)

@JsonClass(generateAdapter = true)
data class LearningModuleItem(
    val id: String,
    val title: String,
    val domain: String,
    val summary: String,
    val sections: List<LearningSection>,
    val relatedToolIds: List<String> = emptyList(),
    val relatedFormulaIds: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class LearningSection(
    val heading: String,
    val body: String
)

@JsonClass(generateAdapter = true)
data class OsiLayerItem(
    val id: String,
    val layerNumber: Int,
    val name: String,
    val pdu: String,
    val protocols: List<String>,
    val devices: List<String>,
    val description: String,
    val troubleshootingTip: String
)

@JsonClass(generateAdapter = true)
data class NetworkPortItem(
    val id: String,
    val port: Int,
    val protocol: String,
    val service: String,
    val category: String,
    val description: String
)

@JsonClass(generateAdapter = true)
data class NetworkReferencesBundle(
    val osiLayers: List<OsiLayerItem>,
    val commonPorts: List<NetworkPortItem>
)
