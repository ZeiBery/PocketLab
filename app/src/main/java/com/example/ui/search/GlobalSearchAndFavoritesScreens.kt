package com.example.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalAppLocale
import com.example.core.localization.tr
import com.example.data.repository.ReferenceContent
import com.example.domain.model.ToolCatalog
import com.example.ui.ResolvedFavorite
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PocketLabTopBar

sealed class SearchResultItem(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String
) {
    class ToolResult(id: String, badge: String, title: String, subtitle: String) :
        SearchResultItem(id, badge, title, subtitle)
    class FormulaResult(id: String, badge: String, title: String, subtitle: String) :
        SearchResultItem(id, badge, title, subtitle)
    class ComponentResult(id: String, badge: String, title: String, subtitle: String) :
        SearchResultItem(id, badge, title, subtitle)
    class ModuleResult(id: String, badge: String, title: String, subtitle: String) :
        SearchResultItem(id, badge, title, subtitle)
    class NetworkPortResult(id: String, badge: String, title: String, subtitle: String) :
        SearchResultItem(id, badge, title, subtitle)
    class LearningResult(id: String, badge: String, title: String, subtitle: String) :
        SearchResultItem(id, badge, title, subtitle)
}

@Composable
fun GlobalSearchScreen(
    referenceContent: ReferenceContent?,
    onOpenTool: (String) -> Unit,
    onOpenFormula: (String) -> Unit,
    onOpenComponent: (String) -> Unit,
    onOpenModule: (String) -> Unit,
    onOpenLearning: (String) -> Unit = {},
    onNavigateBack: () -> Unit
) {
    val locale = LocalAppLocale.current
    var query by remember { mutableStateOf("") }

    val results = remember(query, referenceContent, locale) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return@remember emptyList<SearchResultItem>()

        buildList {
            ToolCatalog.allTools.filter {
                it.titleId.lowercase().contains(q) ||
                    it.titleEn.lowercase().contains(q) ||
                    it.shortDescriptionId.lowercase().contains(q) ||
                    it.shortDescriptionEn.lowercase().contains(q) ||
                    it.keywords.any { kw -> kw.contains(q) }
            }.forEach {
                add(
                    SearchResultItem.ToolResult(
                        it.id,
                        tr(locale, "Alat", "Tool"),
                        it.title(locale),
                        "${it.category.title(locale)} — ${it.shortDescription(locale)}"
                    )
                )
            }

            referenceContent?.formulas?.filter {
                val field = it.engineeringField()
                it.title_id.lowercase().contains(q) ||
                    it.title_en.lowercase().contains(q) ||
                    it.expression.lowercase().contains(q) ||
                    it.domain_id.lowercase().contains(q) ||
                    it.domain_en.lowercase().contains(q) ||
                    field.labelId.lowercase().contains(q) ||
                    field.labelEn.lowercase().contains(q) ||
                    it.explanation_id.lowercase().contains(q) ||
                    it.explanation_en.lowercase().contains(q) ||
                    it.keywords_id.any { kw -> kw.lowercase().contains(q) } ||
                    it.keywords_en.any { kw -> kw.lowercase().contains(q) } ||
                    it.variables.any { v -> v.symbol.lowercase().contains(q) }
            }?.forEach {
                add(
                    SearchResultItem.FormulaResult(
                        it.id,
                        tr(locale, "Rumus", "Formula"),
                        it.title(locale),
                        "${it.engineeringField().label(locale)} — ${it.expression}"
                    )
                )
            }

            referenceContent?.components?.filter {
                it.name_id.lowercase().contains(q) ||
                    it.name_en.lowercase().contains(q) ||
                    it.category_id.lowercase().contains(q) ||
                    it.category_en.lowercase().contains(q) ||
                    it.description_id.lowercase().contains(q) ||
                    it.description_en.lowercase().contains(q)
            }?.forEach {
                add(
                    SearchResultItem.ComponentResult(
                        it.id,
                        tr(locale, "Komponen", "Component"),
                        it.name(locale),
                        "${it.category(locale)} — ${it.description(locale)}"
                    )
                )
            }

            referenceContent?.learningModules?.filter {
                it.title_id.lowercase().contains(q) ||
                    it.title_en.lowercase().contains(q) ||
                    it.summary_id.lowercase().contains(q) ||
                    it.summary_en.lowercase().contains(q) ||
                    it.domain_id.lowercase().contains(q) ||
                    it.domain_en.lowercase().contains(q)
            }?.forEach {
                add(
                    SearchResultItem.ModuleResult(
                        it.id,
                        tr(locale, "Modul", "Module"),
                        it.title(locale),
                        "${it.domain(locale)} — ${it.summary(locale)}"
                    )
                )
            }

            referenceContent?.learningContents?.filter {
                it.title_id.lowercase().contains(q) ||
                    it.title_en.lowercase().contains(q) ||
                    it.concept_id.lowercase().contains(q) ||
                    it.concept_en.lowercase().contains(q) ||
                    it.formula.lowercase().contains(q) ||
                    it.engineeringField().labelId.lowercase().contains(q) ||
                    it.engineeringField().labelEn.lowercase().contains(q)
            }?.forEach {
                add(
                    SearchResultItem.LearningResult(
                        it.id,
                        tr(locale, "Mode Belajar", "Learning Guide"),
                        it.title(locale),
                        "${it.engineeringField().label(locale)} (${it.difficultyLevel().label(locale)}) — ${it.formula}"
                    )
                )
            }

            referenceContent?.commonPorts?.filter {
                it.port.toString() == q ||
                    it.service.lowercase().contains(q) ||
                    it.description_id.lowercase().contains(q) ||
                    it.description_en.lowercase().contains(q)
            }?.forEach {
                add(
                    SearchResultItem.NetworkPortResult(
                        it.id,
                        tr(locale, "Port Jaringan", "Network Port"),
                        "Port ${it.port} (${it.service})",
                        "${it.protocol} — ${it.description(locale)}"
                    )
                )
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = tr(locale, "Pencarian Global", "Global Search"),
            subtitle = tr(locale, "Indeks luring lokal", "Local offline index"),
            onNavigateBack = onNavigateBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(tr(locale, "Cari alat, rumus, komponen, modul, port", "Search tools, formulas, components, modules, ports")) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = tr(locale, "Hapus pencarian", "Clear search"))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .testTag("global_search_input")
                )

                if (query.isBlank()) {
                    EmptyStateView(
                        title = tr(locale, "Cari PocketLab Luring", "Search PocketLab Offline"),
                        description = tr(
                            locale,
                            "Coba kata kunci seperti 'Ohm', '472', 'Subnet', 'Port 443', 'LED', atau 'Kapasitor'.",
                            "Try keywords like 'Ohm', '472', 'Subnet', 'Port 443', 'LED', or 'Capacitor'."
                        )
                    )
                } else if (results.isEmpty()) {
                    EmptyStateView(
                        title = tr(locale, "Tidak ada hasil yang cocok", "No matching items found"),
                        description = tr(
                            locale,
                            "Tidak ada alat, rumus, komponen, atau modul yang cocok dengan '$query'. Coba istilah teknik yang lebih umum.",
                            "No tools, formulas, components, or modules matched '$query'. Try a broader engineering term."
                        )
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(results, key = { "${it.badge}_${it.id}" }) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        when (item) {
                                            is SearchResultItem.ToolResult -> onOpenTool(item.id)
                                            is SearchResultItem.FormulaResult -> onOpenFormula(item.id)
                                            is SearchResultItem.ComponentResult -> onOpenComponent(item.id)
                                            is SearchResultItem.ModuleResult -> onOpenModule(item.id)
                                            is SearchResultItem.NetworkPortResult -> onOpenTool(ToolCatalog.COMMON_PORTS)
                                            is SearchResultItem.LearningResult -> onOpenLearning(item.id)
                                        }
                                    },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = MaterialTheme.shapes.extraSmall
                                        ) {
                                            Text(
                                                text = item.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    favorites: List<ResolvedFavorite>,
    onOpenFavorite: (ResolvedFavorite) -> Unit,
    onRemoveFavorite: (String, String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val locale = LocalAppLocale.current
    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = tr(locale, "Favorit", "Favorites"),
            subtitle = tr(locale, "${favorites.size} item tersemat", "${favorites.size} pinned items"),
            onNavigateBack = onNavigateBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (favorites.isEmpty()) {
                EmptyStateView(
                    title = tr(locale, "Belum ada favorit tersemat", "No favorites pinned yet"),
                    description = tr(
                        locale,
                        "Ketuk ikon bintang pada kalkulator, rumus, komponen, atau modul belajar untuk menambahkannya ke sini.",
                        "Tap the star icon on any calculator, formula, component, or learning module to add it here."
                    )
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(favorites, key = { "${it.entity.itemType}_${it.entity.itemId}" }) { fav ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenFavorite(fav) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(fav.typeLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(fav.title, style = MaterialTheme.typography.titleMedium)
                                    Text(fav.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(
                                    onClick = { onRemoveFavorite(fav.entity.itemType, fav.entity.itemId) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = tr(locale, "Hapus favorit", "Remove favorite"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
