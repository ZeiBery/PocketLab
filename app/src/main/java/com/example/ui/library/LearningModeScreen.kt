package com.example.ui.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLocale
import com.example.core.localization.LocalAppLocale
import com.example.core.localization.tr
import com.example.data.models.FormulaItem
import com.example.data.models.LearningContentItem
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.EngineeringField
import com.example.domain.model.ToolCatalog
import com.example.ui.ReferenceUiState
import com.example.ui.components.BannerTone
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PocketLabTopBar
import com.example.ui.components.StatusBanner
import com.example.ui.theme.MonoFormulaStyle

@Composable
fun LearningDetailScreen(
    learningItem: LearningContentItem?,
    allFormulas: List<FormulaItem>,
    onOpenTool: (String) -> Unit,
    onOpenFormula: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val locale = LocalAppLocale.current
    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = learningItem?.title(locale) ?: tr(locale, "Mode Belajar", "Learning Mode"),
            subtitle = learningItem?.let {
                "${it.engineeringField().label(locale)} • ${it.difficultyLevel().label(locale)}"
            },
            onNavigateBack = onNavigateBack
        )

        if (learningItem == null) {
            EmptyStateView(
                title = tr(locale, "Materi belajar belum tersedia", "Learning guide unavailable"),
                description = tr(
                    locale,
                    "Topik pembelajaran yang diminta belum tersedia secara luring. Jelajahi Pustaka Teknik untuk melihat panduan belajar lainnya.",
                    "The requested learning topic is not yet available offline. Browse the Engineering Library for other study guides."
                ),
                actionLabel = tr(locale, "Kembali", "Go Back"),
                onAction = onNavigateBack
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
                    LearningModeBody(
                        item = learningItem,
                        allFormulas = allFormulas,
                        locale = locale,
                        excludedToolId = null,
                        onOpenTool = onOpenTool,
                        onOpenFormula = onOpenFormula
                    )
                }
            }
        }
    }
}

@Composable
fun ToolLearningSheetContent(
    toolId: String,
    learningContents: List<LearningContentItem>,
    allFormulas: List<FormulaItem>,
    onOpenTool: (String) -> Unit,
    onOpenFormula: (String) -> Unit,
    onClose: () -> Unit
) {
    val locale = LocalAppLocale.current
    val matches = remember(toolId, learningContents) {
        val direct = learningContents.filter { it.toolId == toolId }
        if (direct.isNotEmpty()) direct else learningContents.filter { toolId in it.relatedToolIds }
    }
    var selectedIdx by remember(toolId, matches.size) { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = tr(locale, "Mode Belajar Teknik", "Engineering Learning Mode"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = tr(
                            locale,
                            "Input & hasil kalkulator Anda tetap tersimpan.",
                            "Your active calculator inputs and results remain preserved."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("close_learning_sheet_button")
            ) {
                Icon(Icons.Filled.Close, contentDescription = tr(locale, "Tutup", "Close"))
            }
        }

        if (matches.isEmpty()) {
            EmptyStateView(
                title = tr(locale, "Panduan Belajar Belum Tersedia", "Learning Guide Not Available"),
                description = tr(
                    locale,
                    "Alat ini belum memiliki panduan Mode Belajar khusus. Gunakan Pustaka Teknik untuk membaca rumus dan konsep terkait.",
                    "This tool does not yet have a dedicated Learning Mode guide. Visit the Engineering Library for related formulas and concepts."
                ),
                actionLabel = tr(locale, "Kembali ke Kalkulator", "Return to Calculator"),
                onAction = onClose
            )
        } else {
            if (matches.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    matches.forEachIndexed { idx, candidate ->
                        FilterChip(
                            selected = selectedIdx == idx,
                            onClick = { selectedIdx = idx },
                            label = { Text(candidate.title(locale)) },
                            modifier = Modifier.testTag("learning_topic_chip_$idx")
                        )
                    }
                }
            }

            val currentItem = matches.getOrElse(selectedIdx) { matches.first() }
            Text(
                text = currentItem.title(locale),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            LearningModeBody(
                item = currentItem,
                allFormulas = allFormulas,
                locale = locale,
                excludedToolId = toolId,
                onOpenTool = { targetToolId ->
                    onClose()
                    onOpenTool(targetToolId)
                },
                onOpenFormula = { targetFormulaId ->
                    onClose()
                    onOpenFormula(targetFormulaId)
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearningModeBody(
    item: LearningContentItem,
    allFormulas: List<FormulaItem>,
    locale: AppLocale,
    excludedToolId: String?,
    onOpenTool: (String) -> Unit,
    onOpenFormula: (String) -> Unit
) {
    val field = item.engineeringField()
    val difficulty = item.difficultyLevel()

    // Field & Difficulty metadata badges
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = MaterialTheme.shapes.small
        ) {
            Text(
                text = field.label(locale),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = MaterialTheme.shapes.small
        ) {
            Text(
                text = difficulty.label(locale),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }

    // 1. Concept Overview
    val conceptText = item.concept(locale).trim()
    if (conceptText.isNotEmpty()) {
        LearningSectionCard(title = tr(locale, "Ringkasan Konsep", "Concept Overview")) {
            Text(text = conceptText, style = MaterialTheme.typography.bodyMedium)
        }
    }

    // 2. When to Use
    val whenText = item.whenToUse(locale)?.trim()
    if (!whenText.isNullOrEmpty()) {
        LearningSectionCard(title = tr(locale, "Kapan Digunakan", "When to Use")) {
            Text(text = whenText, style = MaterialTheme.typography.bodyMedium)
        }
    }

    // 3. Formula
    if (item.formula.isNotBlank()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(locale, "Rumus Utama", "Formula"),
                style = MaterialTheme.typography.titleMedium
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.formula,
                    style = MonoFormulaStyle,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

    // 4. Variable Definitions
    if (item.variables.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = tr(locale, "Definisi Variabel", "Variable Definitions"),
                style = MaterialTheme.typography.titleMedium
            )
            item.variables.forEach { v ->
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
                            Text(
                                text = "${v.symbol} — ${v.name(locale)}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${tr(locale, "Satuan", "Unit")}: ${v.unit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // 5. Calculation Steps
    val steps = item.steps(locale).filter { it.isNotBlank() }
    if (steps.isNotEmpty()) {
        LearningSectionCard(title = tr(locale, "Langkah Perhitungan", "Calculation Steps")) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                steps.forEachIndexed { idx, step ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // 6. Result Interpretation
    val interp = item.interpretation(locale)?.trim()
    if (!interp.isNullOrEmpty()) {
        LearningSectionCard(title = tr(locale, "Interpretasi Hasil", "Result Interpretation")) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
                Text(text = interp, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    // 7. Example Case
    val ex = item.example(locale)
    if (ex != null && ex.problem.isNotBlank()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = tr(locale, "Contoh Kasus Akademik", "Worked Example Case"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(text = ex.problem, style = MaterialTheme.typography.bodyMedium)
                ex.solutionSteps.filter { it.isNotBlank() }.forEach { step ->
                    Text(
                        text = "• $step",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (ex.answer.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${tr(locale, "Jawaban", "Answer")}: ${ex.answer}",
                            style = MonoFormulaStyle.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                Text(
                    text = tr(
                        locale,
                        "Catatan: Angka contoh bersifat ilustratif untuk latihan konsep.",
                        "Note: Example numbers are strictly illustrative for concept practice."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // 8. Common Mistakes
    val mistakes = item.commonMistakes(locale).filter { it.isNotBlank() }
    if (mistakes.isNotEmpty()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = tr(locale, "Kesalahan Umum", "Common Mistakes"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                mistakes.forEach { m ->
                    Text(text = "• $m", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    // 9. Related Tools
    val validTools = remember(item.toolId, item.relatedToolIds, excludedToolId) {
        buildList {
            item.toolId?.let { add(it) }
            addAll(item.relatedToolIds)
        }.distinct()
            .filter { it != excludedToolId }
            .mapNotNull { ToolCatalog.findById(it) }
    }
    if (validTools.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = tr(locale, "Kalkulator Terkait", "Related Calculators"),
                style = MaterialTheme.typography.titleMedium
            )
            validTools.forEach { tool ->
                FilledTonalButton(
                    onClick = { onOpenTool(tool.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("learning_open_tool_${tool.id}")
                ) {
                    Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tool.title(locale))
                }
            }
        }
    }

    // 10. Related Formulas
    val formulaMap = remember(allFormulas) { allFormulas.associateBy { it.id } }
    val validFormulas = remember(item.formulaId, item.relatedFormulaIds, formulaMap) {
        buildList {
            if (item.formulaId.isNotBlank()) add(item.formulaId)
            addAll(item.relatedFormulaIds)
        }.distinct().mapNotNull { formulaMap[it] }
    }
    if (validFormulas.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = tr(locale, "Rumus Terkait", "Related Formulas"),
                style = MaterialTheme.typography.titleMedium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                validFormulas.forEach { formula ->
                    AssistChip(
                        onClick = { onOpenFormula(formula.id) },
                        label = { Text(formula.title(locale)) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Functions,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("learning_open_formula_${formula.id}")
                    )
                }
            }
        }
    }
}

@Composable
private fun LearningSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearnHubScreen(
    referenceState: ReferenceUiState,
    onRetryLoad: () -> Unit,
    onOpenLearning: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val locale = LocalAppLocale.current
    var query by remember { mutableStateOf("") }
    var selectedField by remember { mutableStateOf<EngineeringField?>(null) }
    var selectedDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = tr(locale, "Mode Belajar Teknik", "Engineering Learning Hub"),
            subtitle = tr(locale, "Konsep, langkah hitung, contoh & kesalahan umum", "Concepts, step-by-step math, examples & pitfalls"),
            onNavigateBack = onNavigateBack
        )

        when (referenceState) {
            is ReferenceUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ReferenceUiState.Error -> {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatusBanner(BannerTone.ERROR, tr(locale, "Gagal Memuat Materi", "Unable to Load Guides"), referenceState.message)
                    Button(onClick = onRetryLoad, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Text(tr(locale, "Coba Lagi", "Retry"))
                    }
                }
            }
            is ReferenceUiState.Success -> {
                val allItems = referenceState.content.learningContents
                val q = query.trim().lowercase()
                val filtered = remember(allItems, q, selectedField, selectedDifficulty) {
                    allItems.filter { item ->
                        val fieldOk = selectedField == null || item.engineeringField() == selectedField
                        val diffOk = selectedDifficulty == null || item.difficultyLevel() == selectedDifficulty
                        val qOk = q.isEmpty() ||
                            item.title_id.lowercase().contains(q) ||
                            item.title_en.lowercase().contains(q) ||
                            item.concept_id.lowercase().contains(q) ||
                            item.concept_en.lowercase().contains(q) ||
                            item.formula.lowercase().contains(q) ||
                            item.engineeringField().labelId.lowercase().contains(q) ||
                            item.engineeringField().labelEn.lowercase().contains(q)
                        fieldOk && diffOk && qOk
                    }
                }

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxSize()
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            label = { Text(tr(locale, "Cari topik belajar", "Search learning topics")) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("learn_hub_search_input")
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedDifficulty == null,
                                onClick = { selectedDifficulty = null },
                                label = { Text(tr(locale, "Semua Tingkat", "All Levels")) }
                            )
                            DifficultyLevel.entries.forEach { lvl ->
                                FilterChip(
                                    selected = selectedDifficulty == lvl,
                                    onClick = { selectedDifficulty = if (selectedDifficulty == lvl) null else lvl },
                                    label = { Text(lvl.label(locale)) }
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedField == null,
                                onClick = { selectedField = null },
                                label = { Text(tr(locale, "Semua Bidang", "All Fields")) }
                            )
                            EngineeringField.entries.forEach { field ->
                                FilterChip(
                                    selected = selectedField == field,
                                    onClick = { selectedField = if (selectedField == field) null else field },
                                    label = { Text(field.label(locale)) }
                                )
                            }
                        }

                        if (filtered.isEmpty()) {
                            EmptyStateView(
                                title = tr(locale, "Topik tidak ditemukan", "No matching learning guides"),
                                description = tr(
                                    locale,
                                    "Coba atur ulang penyaring bidang atau tingkat kesulitan.",
                                    "Try clearing the field or difficulty filters."
                                ),
                                actionLabel = tr(locale, "Reset Filter", "Reset Filters"),
                                onAction = {
                                    query = ""
                                    selectedField = null
                                    selectedDifficulty = null
                                }
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filtered, key = { it.id }) { item ->
                                    LearningTopicCard(
                                        item = item,
                                        locale = locale,
                                        onClick = { onOpenLearning(item.id) }
                                    )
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
fun LearningTopicCard(
    item: LearningContentItem,
    locale: AppLocale,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("learning_card_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${item.engineeringField().label(locale).uppercase()} • ${item.difficultyLevel().label(locale).uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(text = item.title(locale), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = item.formula,
                    style = MonoFormulaStyle,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.concept(locale),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    }
}
