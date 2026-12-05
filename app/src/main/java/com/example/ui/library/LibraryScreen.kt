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
import com.example.core.localization.LocalAppLocale
import com.example.core.localization.tr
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
import androidx.compose.material3.Surface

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
    val locale = LocalAppLocale.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    val tabs = listOf(
        tr(locale, "Rumus", "Formulas"),
        tr(locale, "Komponen", "Components"),
        tr(locale, "Modul", "Modules")
    )
    val tabKeys = listOf("formulas", "components", "modules")

    val favSet = remember(favorites) {
        favorites.map { it.itemType to it.itemId }.toSet()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = tr(locale, "Pustaka Teknik", "Engineering Library"),
            subtitle = tr(locale, "Rumus, komponen & panduan belajar luring", "Offline formulas, components & study guides")
        )

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title) },
                    modifier = Modifier.testTag("library_tab_${tabKeys[idx]}")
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
                    StatusBanner(BannerTone.ERROR, tr(locale, "Gagal Memuat Pustaka", "Unable to Load Library"), referenceState.message)
                    Button(onClick = onRetryLoad, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Text(tr(locale, "Coba Lagi", "Retry"))
                    }
                }
            }
            is ReferenceUiState.Success -> {
                val content = referenceState.content
                val q = searchQuery.trim().lowercase()

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text(tr(locale, "Saring ${tabs[selectedTab].lowercase()}", "Filter ${tabs[selectedTab].lowercase()}")) },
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
                                q.isEmpty() ||
                                    it.title_id.lowercase().contains(q) ||
                                    it.title_en.lowercase().contains(q) ||
                                    it.domain_id.lowercase().contains(q) ||
                                    it.domain_en.lowercase().contains(q) ||
                                    it.expression.lowercase().contains(q)
                            }
                            if (filtered.isEmpty()) {
                                EmptyStateView(
                                    title = tr(locale, "Rumus tidak ditemukan", "No matching formulas"),
                                    description = tr(locale, "Coba kata kunci lain seperti Ohm, Daya, atau IPv4.", "Try searching another keyword such as Ohm, Power, or IPv4.")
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
                                                    Text(item.domain(locale).uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                                    Text(item.title(locale), style = MaterialTheme.typography.titleMedium)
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
                                q.isEmpty() ||
                                    it.name_id.lowercase().contains(q) ||
                                    it.name_en.lowercase().contains(q) ||
                                    it.category_id.lowercase().contains(q) ||
                                    it.category_en.lowercase().contains(q) ||
                                    it.description_id.lowercase().contains(q) ||
                                    it.description_en.lowercase().contains(q)
                            }
                            if (filtered.isEmpty()) {
                                EmptyStateView(
                                    title = tr(locale, "Komponen tidak ditemukan", "No matching components"),
                                    description = tr(locale, "Coba cari Resistor, Kapasitor, Dioda, atau MOSFET.", "Try searching Resistor, Capacitor, Diode, or MOSFET.")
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
                                                        Text(comp.category(locale).uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                                        Text(comp.symbolText, style = MonoFormulaStyle, color = MaterialTheme.colorScheme.primary)
                                                    }
                                                    Text(comp.name(locale), style = MaterialTheme.typography.titleMedium)
                                                    Text(comp.description(locale), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                q.isEmpty() ||
                                    it.title_id.lowercase().contains(q) ||
                                    it.title_en.lowercase().contains(q) ||
                                    it.domain_id.lowercase().contains(q) ||
                                    it.domain_en.lowercase().contains(q) ||
                                    it.summary_id.lowercase().contains(q) ||
                                    it.summary_en.lowercase().contains(q)
                            }
                            if (filtered.isEmpty()) {
                                EmptyStateView(
                                    title = tr(locale, "Modul belajar tidak ditemukan", "No matching learning modules"),
                                    description = tr(locale, "Hapus penyaring untuk melihat semua materi belajar luring.", "Clear the filter to browse all offline engineering lessons.")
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
                                                    Text(
                                                        tr(
                                                            locale,
                                                            "${mod.domain(locale).uppercase()} • ${mod.sections.size} BAGIAN",
                                                            "${mod.domain(locale).uppercase()} • ${mod.sections.size} SECTIONS"
                                                        ),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                    Text(mod.title(locale), style = MaterialTheme.typography.titleMedium)
                                                    Text(mod.summary(locale), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    val locale = LocalAppLocale.current
    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = formula?.title(locale) ?: tr(locale, "Rumus", "Formula"),
            subtitle = formula?.domain(locale),
            onNavigateBack = onNavigateBack,
            actions = { FavoriteToggleButton(isFavorite, onToggleFavorite) }
        )
        if (formula == null) {
            EmptyStateView(
                tr(locale, "Rumus tidak ditemukan", "Formula not found"),
                tr(locale, "Kembali ke pustaka untuk menelusuri rumus.", "Return to the library to browse formulas.")
            )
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
                    Text(tr(locale, "Penjelasan", "Explanation"), style = MaterialTheme.typography.titleMedium)
                    Text(formula.explanation(locale), style = MaterialTheme.typography.bodyMedium)

                    Text(tr(locale, "Definisi Variabel", "Variable Definitions"), style = MaterialTheme.typography.titleMedium)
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
                                    Text("${v.symbol} — ${v.name(locale)}", style = MaterialTheme.typography.titleSmall)
                                    Text("${tr(locale, "Satuan", "Unit")}: ${v.unit}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                            Text(tr(locale, "Buka ${tool.title(locale)}", "Open ${tool.title(locale)}"))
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
    val locale = LocalAppLocale.current
    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = component?.name(locale) ?: tr(locale, "Komponen", "Component"),
            subtitle = component?.category(locale),
            onNavigateBack = onNavigateBack,
            actions = { FavoriteToggleButton(isFavorite, onToggleFavorite) }
        )
        if (component == null) {
            EmptyStateView(
                tr(locale, "Komponen tidak ditemukan", "Component not found"),
                tr(locale, "Kembali ke pustaka untuk melihat komponen.", "Return to the library to browse components.")
            )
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
                            Text(tr(locale, "Simbol Skematik", "Schematic Symbol"), style = MaterialTheme.typography.labelSmall)
                            Text(component.symbolText, style = MonoFormulaStyle, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                    Text(tr(locale, "Fungsi", "Function"), style = MaterialTheme.typography.titleMedium)
                    Text(component.description(locale), style = MaterialTheme.typography.bodyMedium)

                    Text(tr(locale, "Parameter Utama", "Key Parameters"), style = MaterialTheme.typography.titleMedium)
                    component.keyParameters(locale).forEach { param ->
                        Text("• $param", style = MaterialTheme.typography.bodyMedium)
                    }

                    Text(tr(locale, "Catatan Penggunaan Praktis", "Practical Usage Notes"), style = MaterialTheme.typography.titleMedium)
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(component.usageNotes(locale), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                    }

                    val tool = component.relatedToolId?.let { ToolCatalog.findById(it) }
                    if (tool != null) {
                        Button(
                            onClick = { onOpenTool(tool.id) },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Calculate, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(tr(locale, "Buka ${tool.title(locale)}", "Open ${tool.title(locale)}"))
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
    val locale = LocalAppLocale.current
    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = module?.title(locale) ?: tr(locale, "Modul Belajar", "Learning Module"),
            subtitle = module?.domain(locale),
            onNavigateBack = onNavigateBack,
            actions = { FavoriteToggleButton(isFavorite, onToggleFavorite) }
        )
        if (module == null) {
            EmptyStateView(
                tr(locale, "Modul tidak ditemukan", "Module not found"),
                tr(locale, "Kembali ke pustaka untuk membaca modul belajar.", "Return to the library to browse learning modules.")
            )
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
                    Text(module.summary(locale), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                    module.sections.forEach { section ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(section.heading(locale), style = MaterialTheme.typography.titleMedium)
                                Text(section.body(locale), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    if (module.relatedToolIds.isNotEmpty()) {
                        Text(tr(locale, "Latihan dengan Kalkulator", "Practice with Calculators"), style = MaterialTheme.typography.titleMedium)
                        module.relatedToolIds.mapNotNull { ToolCatalog.findById(it) }.forEach { tool ->
                            FilledTonalButton(
                                onClick = { onOpenTool(tool.id) },
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Calculate, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(tool.title(locale))
                            }
                        }
                    }

                    if (module.relatedFormulaIds.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(tr(locale, "Rumus Terkait", "Related Formulas"), style = MaterialTheme.typography.titleMedium)
                        module.relatedFormulaIds.forEach { formulaId ->
                            FilledTonalButton(
                                onClick = { onOpenFormula(formulaId) },
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Text(tr(locale, "Lihat Rumus: $formulaId", "View Formula: $formulaId"))
                            }
                        }
                    }
                }
            }
        }
    }
}
