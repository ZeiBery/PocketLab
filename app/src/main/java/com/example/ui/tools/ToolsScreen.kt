package com.example.ui.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.local.FavoriteEntity
import com.example.data.repository.FavoriteItemTypes
import com.example.domain.model.ToolCatalog
import com.example.domain.model.ToolCategory
import com.example.ui.components.FavoriteToggleButton
import com.example.ui.components.PocketLabTopBar

@Composable
fun ToolsScreen(
    initialCategoryId: String? = null,
    favorites: List<FavoriteEntity>,
    onToggleFavorite: (String) -> Unit,
    onOpenTool: (String) -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    val locale = LocalAppLocale.current
    var selectedCategory by remember(initialCategoryId) {
        mutableStateOf(ToolCategory.entries.find { it.id == initialCategoryId })
    }

    val favoriteToolIds = remember(favorites) {
        favorites.filter { it.itemType == FavoriteItemTypes.TOOL }.map { it.itemId }.toSet()
    }

    val displayedTools = remember(selectedCategory) {
        if (selectedCategory == null) ToolCatalog.allTools
        else ToolCatalog.byCategory(selectedCategory!!)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = selectedCategory?.title(locale) ?: tr(locale, "Alat Teknik", "Engineering Tools"),
            subtitle = tr(locale, "${displayedTools.size} alat & referensi luring", "${displayedTools.size} offline tools & references"),
            onNavigateBack = onNavigateBack
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text(tr(locale, "Semua (${ToolCatalog.allTools.size})", "All (${ToolCatalog.allTools.size})")) },
                    modifier = Modifier.testTag("filter_all_tools")
                )
            }
            items(ToolCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.title(locale)) },
                    modifier = Modifier.testTag("filter_cat_${cat.id}")
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(displayedTools, key = { it.id }) { tool ->
                    val isFav = tool.id in favoriteToolIds
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTool(tool.id) }
                            .testTag("tool_card_${tool.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = MaterialTheme.shapes.extraSmall
                                    ) {
                                        Text(
                                            text = tool.category.title(locale),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (tool.isReferenceOnly) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.tertiaryContainer,
                                            shape = MaterialTheme.shapes.extraSmall
                                        ) {
                                            Text(
                                                text = tr(locale, "Referensi", "Reference"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = tool.title(locale),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = tool.shortDescription(locale),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FavoriteToggleButton(
                                isFavorite = isFav,
                                onToggle = { onToggleFavorite(tool.id) },
                                testTag = "fav_tool_${tool.id}"
                            )
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = tr(locale, "Buka ${tool.title(locale)}", "Open ${tool.title(locale)}"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
