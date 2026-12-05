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
    class ToolResult(id: String, title: String, subtitle: String) :
        SearchResultItem(id, "Tool", title, subtitle)
    class FormulaResult(id: String, title: String, subtitle: String) :
        SearchResultItem(id, "Formula", title, subtitle)
    class ComponentResult(id: String, title: String, subtitle: String) :
        SearchResultItem(id, "Component", title, subtitle)
    class ModuleResult(id: String, title: String, subtitle: String) :
        SearchResultItem(id, "Module", title, subtitle)
    class NetworkPortResult(id: String, title: String, subtitle: String) :
        SearchResultItem(id, "Network Port", title, subtitle)
}

@Composable
fun GlobalSearchScreen(
    referenceContent: ReferenceContent?,
    onOpenTool: (String) -> Unit,
    onOpenFormula: (String) -> Unit,
    onOpenComponent: (String) -> Unit,
    onOpenModule: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    val results = remember(query, referenceContent) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return@remember emptyList<SearchResultItem>()

        buildList {
            ToolCatalog.allTools.filter {
                it.title.lowercase().contains(q) ||
                    it.shortDescription.lowercase().contains(q) ||
                    it.keywords.any { kw -> kw.contains(q) }
            }.forEach {
                add(SearchResultItem.ToolResult(it.id, it.title, "${it.category.title} — ${it.shortDescription}"))
            }

            referenceContent?.formulas?.filter {
                it.title.lowercase().contains(q) ||
                    it.expression.lowercase().contains(q) ||
                    it.domain.lowercase().contains(q)
            }?.forEach {
                add(SearchResultItem.FormulaResult(it.id, it.title, "${it.domain} — ${it.expression}"))
            }

            referenceContent?.components?.filter {
                it.name.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.description.lowercase().contains(q)
            }?.forEach {
                add(SearchResultItem.ComponentResult(it.id, it.name, "${it.category} — ${it.description}"))
            }

            referenceContent?.learningModules?.filter {
                it.title.lowercase().contains(q) ||
                    it.summary.lowercase().contains(q) ||
                    it.domain.lowercase().contains(q)
            }?.forEach {
                add(SearchResultItem.ModuleResult(it.id, it.title, "${it.domain} — ${it.summary}"))
            }

            referenceContent?.commonPorts?.filter {
                it.port.toString() == q ||
                    it.service.lowercase().contains(q) ||
                    it.description.lowercase().contains(q)
            }?.forEach {
                add(SearchResultItem.NetworkPortResult(it.id, "Port ${it.port} (${it.service})", "${it.protocol} — ${it.description}"))
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = "Global Search",
            subtitle = "Local offline index",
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
                    label = { Text("Search tools, formulas, components, modules, ports") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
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
                        title = "Search PocketLab Offline",
                        description = "Try keywords like 'Ohm', '472', 'Subnet', 'Port 443', 'LED', or 'Capacitor'."
                    )
                } else if (results.isEmpty()) {
                    EmptyStateView(
                        title = "No matching items found",
                        description = "No tools, formulas, components, or modules matched '$query'. Try a broader engineering term."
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
    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = "Favorites",
            subtitle = "${favorites.size} pinned items",
            onNavigateBack = onNavigateBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (favorites.isEmpty()) {
                EmptyStateView(
                    title = "No favorites pinned yet",
                    description = "Tap the star icon on any calculator, formula, component, or learning module to add it here."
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
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove favorite")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
