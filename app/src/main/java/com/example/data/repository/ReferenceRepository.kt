package com.example.data.repository

import android.content.Context
import com.example.data.models.ComponentItem
import com.example.data.models.FormulaItem
import com.example.data.models.LearningContentItem
import com.example.data.models.LearningModuleItem
import com.example.data.models.NetworkPortItem
import com.example.data.models.NetworkReferencesBundle
import com.example.data.models.OsiLayerItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ReferenceContent(
    val formulas: List<FormulaItem>,
    val components: List<ComponentItem>,
    val learningModules: List<LearningModuleItem>,
    val osiLayers: List<OsiLayerItem>,
    val commonPorts: List<NetworkPortItem>,
    val learningContents: List<LearningContentItem> = emptyList()
)

class ReferenceRepository(
    private val context: Context,
    private val moshi: Moshi
) {
    @Volatile
    private var cached: ReferenceContent? = null

    suspend fun loadAll(): Result<ReferenceContent> = withContext(Dispatchers.IO) {
        cached?.let { return@withContext Result.success(it) }
        runCatching {
            val formulas = readAssetList<FormulaItem>("formulas.json")
            val components = readAssetList<ComponentItem>("components.json")
            val modules = readAssetList<LearningModuleItem>("learning_modules.json")
            val networkBundle = readAssetObject<NetworkReferencesBundle>("network_references.json")
            val learningContents = readAssetList<LearningContentItem>("learning_content.json")

            ReferenceContent(
                formulas = formulas,
                components = components,
                learningModules = modules,
                osiLayers = networkBundle.osiLayers.sortedByDescending { it.layerNumber },
                commonPorts = networkBundle.commonPorts.sortedBy { it.port },
                learningContents = learningContents
            ).also { cached = it }
        }
    }

    private inline fun <reified T> readAssetList(fileName: String): List<T> {
        val type = Types.newParameterizedType(List::class.java, T::class.java)
        val adapter = moshi.adapter<List<T>>(type)
        val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
        return adapter.fromJson(json)
            ?: throw IllegalStateException("Failed to parse $fileName")
    }

    private inline fun <reified T> readAssetObject(fileName: String): T {
        val adapter = moshi.adapter(T::class.java)
        val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
        return adapter.fromJson(json)
            ?: throw IllegalStateException("Failed to parse $fileName")
    }
}
