package com.example.ui.library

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.FavoriteEntity
import com.example.data.models.ComponentItem
import com.example.data.models.FormulaItem
import com.example.data.models.LearningModuleItem
import com.example.data.repository.FavoriteItemTypes
import com.example.domain.model.ToolCatalog
import com.example.ui.ReferenceUiState
import com.example.ui.components.BannerTone
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FavoriteToggleButton
import com.example.ui.components.PocketLabTopBar
import com.example.ui.components.StatusBanner
import com.example.ui.theme.MonoFormulaStyle

@Composable
fun LibraryScreen(
    referenceState: ReferenceUiState,
    favorites: List<FavoriteEntity>,
    onRetryLoad: () -> Unit,
    onToggleFavorite: (String, String) -> Unit,
    onOpenFormula: (String) -> Unit,
    onOpenComponent: (String) -> Unit,
    onOpenModule: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    val tabs = listOf("Formulas", "Components", "Modules")

    val favSet = remember(favorites) {
        favorites.map { it.itemType to it.itemId }.toSet()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = "Engineering Library",
            subtitle = "Offline formulas, components & study guides"
        )

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title) },
                    modifier = Modifier.testTag("library_tab_${title.lowercase()}")
                )
            }
        }

        when (referenceState) {
            is ReferenceUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ReferenceUiState.Error -> {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatusBanner(BannerTone.ERROR, "Unable to Load Library", referenceState.message)
                    Button(onClick = onRetryLoad, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Text("Retry")
                    }
                }
            }
            is ReferenceUiState.Success -> {
                val content = referenceState.content
                val q = searchQuery.trim().lowercase()

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Filter ${tabs[selectedTab].lowercase()}") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("library_search_input")
                )

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (selectedTab) {
                        0 -> {
                            val filtered = content.formulas.filter {
                                q.isEmpty() || it.title.lowercase().contains(q) ||
                                    it.domain.lowercase().contains(q) ||
                                    it.expression.lowercase().contains(q)
                            }
                            if (filtered.isEmpty()) {
                                EmptyStateView(
                                    title = "No matching formulas",
                                    description = "Try searching another keyword such as Ohm, Power, or IPv4."
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filtered, key = { it.id }) { item ->
                                        val isFav = (FavoriteItemTypes.FORMULA to item.id) in favSet
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenFormula(item.id) }
                                                .testTag("formula_card_${item.id}"),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(item.domain.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                                                    Text(item.expression, style = MonoFormulaStyle, color = MaterialTheme.colorScheme.primary)
                                                }
                                                FavoriteToggleButton(
                                                    isFavorite = isFav,
                                                    onToggle = { onToggleFavorite(FavoriteItemTypes.FORMULA, item.id) }
                                                )
                                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            val filtered = content.components.filter {
                                q.isEmpty() || it.name.lowercase().contains(q) ||
                                    it.category.lowercase().contains(q) ||
                                    it.description.lowercase().contains(q)
                            }
                            if (filtered.isEmpty()) {
                                EmptyStateView(
                                    title = "No matching components",
                                    description = "Try searching Resistor, Capacitor, Diode, or MOSFET."
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filtered, key = { it.id }) { comp ->
                                        val isFav = (FavoriteItemTypes.COMPONENT to comp.id) in favSet
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenComponent(comp.id) }
                                                .testTag("component_card_${comp.id}"),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Text(comp.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                                        Text(comp.symbolText, style = MonoFormulaStyle, color = MaterialTheme.colorScheme.primary)
                                                    }
                                                    Text(comp.name, style = MaterialTheme.typography.titleMedium)
                                                    Text(comp.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                FavoriteToggleButton(
                                                    isFavorite = isFav,
                                                    onToggle = { onToggleFavorite(FavoriteItemTypes.COMPONENT, comp.id) }
                                                )
                                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            val filtered = content.learningModules.filter {
                                q.isEmpty() || it.title.lowercase().contains(q) ||
                                    it.domain.lowercase().contains(q) ||
                                    it.summary.lowercase().contains(q)
                            }
                            if (filtered.isEmpty()) {
                                EmptyStateView(
                                    title = "No matching learning modules",
                                    description = "Clear the filter to browse all offline engineering lessons."
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filtered, key = { it.id }) { mod ->
                                        val isFav = (FavoriteItemTypes.MODULE to mod.id) in favSet
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenModule(mod.id) }
                                                .testTag("module_card_${mod.id}"),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text("${mod.domain.uppercase()} • ${mod.sections.size} SECTIONS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                                    Text(mod.title, style = MaterialTheme.typography.titleMedium)
                                                    Text(mod.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                FavoriteToggleButton(
                                                    isFavorite = isFav,
                                                    onToggle = { onToggleFavorite(FavoriteItemTypes.MODULE, mod.id) }
                                                )
                                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                                            }
                                        }
                                    }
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
fun FormulaDetailScreen(
    formula: FormulaItem?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenTool: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = formula?.title ?: "Formula",
            subtitle = formula?.domain,
            onNavigateBack = onNavigateBack,
            actions = { FavoriteToggleButton(isFavorite, onToggleFavorite) }
        )
        if (formula == null) {
            EmptyStateView("Formula not found", "Return to the library to browse formulas.")
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = formula.expression,
                            style = MonoFormulaStyle,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                    Text("Explanation", style = MaterialTheme.typography.titleMedium)
                    Text(formula.explanation, style = MaterialTheme.typography.bodyMedium)

                    Text("Variable Definitions", style = MaterialTheme.typography.titleMedium)
                    formula.variables.forEach { v ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${v.symbol} — ${v.name}", style = MaterialTheme.typography.titleSmall)
                                    Text("Unit: ${v.unit}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    val tool = formula.relatedToolId?.let { ToolCatalog.findById(it) }
                    if (tool != null) {
                        Button(
                            onClick = { onOpenTool(tool.id) },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Calculate, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Open ${tool.title}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComponentDetailScreen(
    component: ComponentItem?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenTool: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = component?.name ?: "Component",
            subtitle = component?.category,
            onNavigateBack = onNavigateBack,
            actions = { FavoriteToggleButton(isFavorite, onToggleFavorite) }
        )
        if (component == null) {
            EmptyStateView("Component not found", "Return to the library to browse components.")
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Schematic Symbol", style = MaterialTheme.typography.labelSmall)
                            Text(component.symbolText, style = MonoFormulaStyle, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                    Text("Function", style = MaterialTheme.typography.titleMedium)
                    Text(component.description, style = MaterialTheme.typography.bodyMedium)

                    Text("Key Parameters", style = MaterialTheme.typography.titleMedium)
                    component.keyParameters.forEach { param ->
                        Text("• $param", style = MaterialTheme.typography.bodyMedium)
                    }

                    Text("Practical Usage Notes", style = MaterialTheme.typography.titleMedium)
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(component.usageNotes, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                    }

                    val tool = component.relatedToolId?.let { ToolCatalog.findById(it) }
                    if (tool != null) {
                        Button(
                            onClick = { onOpenTool(tool.id) },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Calculate, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Open ${tool.title}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LearningModuleDetailScreen(
    module: LearningModuleItem?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenFormula: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = module?.title ?: "Learning Module",
            subtitle = module?.domain,
            onNavigateBack = onNavigateBack,
            actions = { FavoriteToggleButton(isFavorite, onToggleFavorite) }
        )
        if (module == null) {
            EmptyStateView("Module not found", "Return to the library to browse learning modules.")
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(module.summary, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                    module.sections.forEach { section ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(section.heading, style = MaterialTheme.typography.titleMedium)
                                Text(section.body, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    if (module.relatedToolIds.isNotEmpty()) {
                        Text("Practice with Calculators", style = MaterialTheme.typography.titleMedium)
                        module.relatedToolIds.mapNotNull { ToolCatalog.findById(it) }.forEach { tool ->
                            FilledTonalButton(
                                onClick = { onOpenTool(tool.id) },
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Calculate, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(tool.title)
                            }
                        }
                    }

                    if (module.relatedFormulaIds.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Related Formulas", style = MaterialTheme.typography.titleMedium)
                        module.relatedFormulaIds.forEach { formulaId ->
                            FilledTonalButton(
                                onClick = { onOpenFormula(formulaId) },
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Text("View Formula: $formulaId")
                            }
                        }
                    }
                }
            }
        }
    }
}
