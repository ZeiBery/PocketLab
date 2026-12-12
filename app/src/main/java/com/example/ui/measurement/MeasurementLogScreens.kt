package com.example.ui.measurement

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLocale
import com.example.core.localization.LocalAppLocale
import com.example.core.localization.tr
import com.example.core.units.NumberFormatter
import com.example.data.local.MeasurementEntryEntity
import com.example.data.local.MeasurementLogEntity
import com.example.data.local.MeasurementLogWithEntries
import com.example.domain.measurement.MeasurementEntryDraft
import com.example.domain.measurement.MeasurementListFilter
import com.example.domain.measurement.MeasurementLogValidationErrors
import com.example.domain.measurement.MeasurementLogValidationResult
import com.example.domain.measurement.MeasurementLogValidator
import com.example.domain.measurement.MeasurementSortOrder
import com.example.domain.measurement.MeasurementStatisticsCalculator
import com.example.domain.model.EngineeringField
import com.example.ui.components.BannerTone
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PocketLabTopBar
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.StatusBanner
import com.example.ui.theme.MonoFormulaStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.UUID

private fun formatMeasurementDate(epochMillis: Long, locale: AppLocale): String {
    val pattern = if (locale == AppLocale.ID) "dd MMM yyyy" else "MMM dd, yyyy"
    return SimpleDateFormat(pattern, locale.toJavaLocale()).format(Date(epochMillis))
}

private val commonMeasurementUnits = listOf(
    "mm", "cm", "m", "V", "mV", "A", "mA", "Ω", "kΩ", "W", "°C", "Hz", "s"
)

private val entryDraftListSaver = listSaver<List<MeasurementEntryDraft>, String>(
    save = { list ->
        list.flatMap { d ->
            listOf(d.id, d.label, d.valueText, d.unit, d.notes)
        }
    },
    restore = { flat ->
        flat.chunked(5).mapNotNull { chunk ->
            if (chunk.size == 5) {
                MeasurementEntryDraft(
                    id = chunk[0],
                    label = chunk[1],
                    valueText = chunk[2],
                    unit = chunk[3],
                    notes = chunk[4]
                )
            } else null
        }
    }
)

@Composable
fun MeasurementLogListScreen(
    logs: List<MeasurementLogWithEntries>,
    onCreateLog: () -> Unit,
    onOpenLog: (String) -> Unit,
    onDeleteLog: (String) -> Unit
) {
    val locale = LocalAppLocale.current
    var query by rememberSaveable { mutableStateOf("") }
    var sortOrderName by rememberSaveable { mutableStateOf(MeasurementSortOrder.NEWEST_FIRST.name) }
    var pendingDeleteLog by remember { mutableStateOf<MeasurementLogWithEntries?>(null) }

    val sortOrder = remember(sortOrderName) {
        MeasurementSortOrder.entries.find { it.name == sortOrderName } ?: MeasurementSortOrder.NEWEST_FIRST
    }

    val displayedLogs = remember(logs, query, sortOrder) {
        MeasurementListFilter.filterAndSort(logs, query, sortOrder)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateLog,
                modifier = Modifier.testTag("measurement_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = tr(locale, "Buat catatan pengukuran", "Create measurement log")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PocketLabTopBar(
                title = tr(locale, "Catatan Pengukuran", "Measurement Logs"),
                subtitle = tr(
                    locale,
                    "${logs.size} sesi pengukuran tersimpan lokal",
                    "${logs.size} measurement sessions stored locally"
                ),
                actions = {
                    IconButton(
                        onClick = onCreateLog,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("measurement_add_top_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = tr(locale, "Tambah Log", "Add Log")
                        )
                    }
                }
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
                        label = { Text(tr(locale, "Cari judul atau objek...", "Search title or object...")) },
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
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("measurement_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MeasurementSortOrder.entries.forEach { order ->
                            FilterChip(
                                selected = sortOrder == order,
                                onClick = { sortOrderName = order.name },
                                label = { Text(tr(locale, order.labelId, order.labelEn)) },
                                modifier = Modifier.testTag("measurement_sort_${order.name.lowercase()}")
                            )
                        }
                    }

                    if (logs.isEmpty()) {
                        EmptyStateView(
                            title = tr(locale, "Belum ada catatan pengukuran", "No measurement logs yet"),
                            description = tr(
                                locale,
                                "Catat hasil pengukuran praktik atau laboratorium Anda secara terstruktur dan hitung statistik deskriptif otomatis secara luring.",
                                "Record structured lab or workshop measurements and compute offline descriptive statistics automatically."
                            ),
                            actionLabel = tr(locale, "Buat Catatan Baru", "Create New Log"),
                            onAction = onCreateLog
                        )
                    } else if (displayedLogs.isEmpty()) {
                        EmptyStateView(
                            title = tr(locale, "Catatan tidak ditemukan", "No matching logs"),
                            description = tr(
                                locale,
                                "Tidak ada catatan dengan judul atau nama objek '$query'.",
                                "No measurement logs match title or object '$query'."
                            ),
                            actionLabel = tr(locale, "Hapus Pencarian", "Clear Search"),
                            onAction = { query = "" }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(displayedLogs, key = { it.log.id }) { item ->
                                val log = item.log
                                val entryCount = item.entries.size
                                val field = log.categoryId?.let { EngineeringField.fromId(it) }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenLog(log.id) }
                                        .testTag("measurement_log_card_${log.id}"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = formatMeasurementDate(log.dateEpochMillis, locale),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                                if (field != null) {
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                                        shape = MaterialTheme.shapes.extraSmall
                                                    ) {
                                                        Text(
                                                            text = field.label(locale),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = log.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val subtitleParts = buildList {
                                                log.activityName?.takeIf { it.isNotBlank() }?.let { add(it) }
                                                log.objectName?.takeIf { it.isNotBlank() }?.let { add("${tr(locale, "Objek", "Object")}: $it") }
                                            }
                                            if (subtitleParts.isNotEmpty()) {
                                                Text(
                                                    text = subtitleParts.joinToString(" • "),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Surface(
                                                color = if (entryCount == 0) {
                                                    MaterialTheme.colorScheme.surfaceVariant
                                                } else {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                                },
                                                shape = MaterialTheme.shapes.extraSmall
                                            ) {
                                                Text(
                                                    text = if (entryCount == 0) {
                                                        tr(locale, "Log kosong", "Empty log")
                                                    } else {
                                                        tr(locale, "$entryCount baris data", "$entryCount measurements")
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (entryCount == 0) {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    } else {
                                                        MaterialTheme.colorScheme.onPrimaryContainer
                                                    },
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            IconButton(
                                                onClick = { pendingDeleteLog = item },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("delete_log_button_${log.id}")
                                            ) {
                                                Icon(
                                                    Icons.Filled.Delete,
                                                    contentDescription = tr(locale, "Hapus catatan", "Delete log"),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(
                                                Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.padding(end = 10.dp)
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
    }

    pendingDeleteLog?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteLog = null },
            title = { Text(tr(locale, "Hapus Catatan Pengukuran?", "Delete Measurement Log?")) },
            text = {
                Text(
                    tr(
                        locale,
                        "Catatan '${target.log.title}' beserta ${target.entries.size} baris pengukurannya akan dihapus permanen.",
                        "Log '${target.log.title}' and its ${target.entries.size} measurement rows will be permanently deleted."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteLog(target.log.id)
                        pendingDeleteLog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_log_button")
                ) {
                    Text(tr(locale, "Hapus", "Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteLog = null }) {
                    Text(tr(locale, "Batal", "Cancel"))
                }
            }
        )
    }
}

@Composable
fun MeasurementLogDetailScreen(
    logWithEntries: MeasurementLogWithEntries?,
    onEditLog: (String) -> Unit,
    onDeleteLog: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val locale = LocalAppLocale.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = logWithEntries?.log?.title ?: tr(locale, "Detail Pengukuran", "Measurement Detail"),
            subtitle = logWithEntries?.log?.let { formatMeasurementDate(it.dateEpochMillis, locale) },
            onNavigateBack = onNavigateBack,
            actions = {
                if (logWithEntries != null) {
                    Row {
                        IconButton(
                            onClick = { onEditLog(logWithEntries.log.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("measurement_edit_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = tr(locale, "Ubah", "Edit"))
                        }
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("measurement_delete_button")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = tr(locale, "Hapus", "Delete"))
                        }
                    }
                }
            }
        )

        if (logWithEntries == null) {
            EmptyStateView(
                title = tr(locale, "Catatan tidak ditemukan", "Measurement log not found"),
                description = tr(locale, "Catatan mungkin sudah dihapus.", "This log may have been removed."),
                actionLabel = tr(locale, "Kembali", "Go Back"),
                onAction = onNavigateBack
            )
        } else {
            val log = logWithEntries.log
            val entries = remember(logWithEntries.entries) { logWithEntries.sortedEntries }
            val statsGroups = remember(entries) { MeasurementStatisticsCalculator.computeGroups(entries) }
            val field = log.categoryId?.let { EngineeringField.fromId(it) }

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Metadata Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(locale, "Informasi Sesi", "Session Info"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (field != null) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(
                                            text = field.label(locale),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Text("${tr(locale, "Tanggal", "Date")}: ${formatMeasurementDate(log.dateEpochMillis, locale)}", style = MaterialTheme.typography.bodyMedium)
                            log.activityName?.takeIf { it.isNotBlank() }?.let {
                                Text("${tr(locale, "Kegiatan/Praktikum", "Activity")}: $it", style = MaterialTheme.typography.bodyMedium)
                            }
                            log.objectName?.takeIf { it.isNotBlank() }?.let {
                                Text("${tr(locale, "Objek/Benda Uji", "Measured Object")}: $it", style = MaterialTheme.typography.bodyMedium)
                            }
                            log.notes?.takeIf { it.isNotBlank() }?.let {
                                Text("${tr(locale, "Catatan", "Notes")}: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Entries Section
                    Text(
                        text = tr(locale, "Data Pengukuran (${entries.size})", "Measurement Entries (${entries.size})"),
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (entries.isEmpty()) {
                        StatusBanner(
                            tone = BannerTone.INFO,
                            title = tr(locale, "Log Pengukuran Kosong", "Empty Measurement Log"),
                            message = tr(
                                locale,
                                "Log ini belum memiliki baris pengukuran. Ketuk tombol di bawah untuk mulai menambahkan data.",
                                "This log currently has no measurement rows. Tap below to add recorded values."
                            )
                        )
                        FilledTonalButton(
                            onClick = { onEditLog(log.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(tr(locale, "Tambah Baris Pengukuran", "Add Measurement Rows"))
                        }
                    } else {
                        entries.forEachIndexed { idx, entry ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("measurement_entry_detail_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "#${idx + 1} • ${entry.label}",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        entry.notes?.takeIf { it.isNotBlank() }?.let { note ->
                                            Text(
                                                text = note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = "${NumberFormatter.formatGeneral(entry.value, locale)} ${entry.unit}",
                                        style = MonoFormulaStyle.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Descriptive Statistics Section
                        if (statsGroups.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tr(locale, "Statistik Deskriptif", "Descriptive Statistics"),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = tr(
                                    locale,
                                    "Dihitung terpisah untuk setiap kombinasi label parameter dan satuan yang sama (tanpa konversi otomatis atau penilaian kelayakan).",
                                    "Computed separately per matching parameter label and unit (no cross-unit conversion or pass/fail judgment)."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            statsGroups.forEachIndexed { groupIdx, group ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("stats_group_$groupIdx")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${group.displayLabel} (${group.unit})",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        ResultMetricRow(
                                            label = tr(locale, "Jumlah Data (n)", "Count (n)"),
                                            value = NumberFormatter.formatInteger(group.count.toLong(), locale),
                                            unit = ""
                                        )
                                        ResultMetricRow(
                                            label = tr(locale, "Rata-rata (Mean)", "Mean"),
                                            value = NumberFormatter.formatGeneral(group.mean, locale),
                                            unit = group.unit,
                                            highlight = true
                                        )
                                        ResultMetricRow(
                                            label = tr(locale, "Minimum (Min)", "Min"),
                                            value = NumberFormatter.formatGeneral(group.min, locale),
                                            unit = group.unit
                                        )
                                        ResultMetricRow(
                                            label = tr(locale, "Maksimum (Max)", "Max"),
                                            value = NumberFormatter.formatGeneral(group.max, locale),
                                            unit = group.unit
                                        )
                                        ResultMetricRow(
                                            label = tr(locale, "Rentang (Max − Min)", "Range"),
                                            value = NumberFormatter.formatGeneral(group.range, locale),
                                            unit = group.unit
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

    if (showDeleteDialog && logWithEntries != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(tr(locale, "Hapus Catatan Pengukuran?", "Delete Measurement Log?")) },
            text = {
                Text(
                    tr(
                        locale,
                        "Catatan '${logWithEntries.log.title}' dan seluruh baris datanya akan dihapus permanen.",
                        "Log '${logWithEntries.log.title}' and all of its measurement rows will be permanently deleted."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteLog(logWithEntries.log.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_detail_log_button")
                ) {
                    Text(tr(locale, "Hapus", "Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(tr(locale, "Batal", "Cancel"))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MeasurementLogEditorScreen(
    existingLog: MeasurementLogWithEntries?,
    onSave: (MeasurementLogEntity, List<MeasurementEntryEntity>) -> Unit,
    onNavigateBack: () -> Unit
) {
    val locale = LocalAppLocale.current
    val initialKey = existingLog?.log?.id ?: "new"

    var title by rememberSaveable(initialKey) { mutableStateOf(existingLog?.log?.title.orEmpty()) }
    var activityName by rememberSaveable(initialKey) { mutableStateOf(existingLog?.log?.activityName.orEmpty()) }
    var objectName by rememberSaveable(initialKey) { mutableStateOf(existingLog?.log?.objectName.orEmpty()) }
    var dateEpochMillis by rememberSaveable(initialKey) {
        mutableStateOf(existingLog?.log?.dateEpochMillis ?: System.currentTimeMillis())
    }
    var selectedCategoryId by rememberSaveable(initialKey) { mutableStateOf(existingLog?.log?.categoryId) }
    var notes by rememberSaveable(initialKey) { mutableStateOf(existingLog?.log?.notes.orEmpty()) }

    var entryDrafts by rememberSaveable(initialKey, stateSaver = entryDraftListSaver) {
        mutableStateOf(
            existingLog?.sortedEntries?.map { e ->
                MeasurementEntryDraft(
                    id = e.id,
                    label = e.label,
                    valueText = NumberFormatter.formatGeneral(e.value, locale),
                    unit = e.unit,
                    notes = e.notes.orEmpty()
                )
            }.orEmpty()
        )
    }

    var validationErrors by remember { mutableStateOf(MeasurementLogValidationErrors()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var pendingDeleteRowId by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = if (existingLog == null) {
                tr(locale, "Catatan Pengukuran Baru", "New Measurement Log")
            } else {
                tr(locale, "Ubah Catatan Pengukuran", "Edit Measurement Log")
            },
            onNavigateBack = onNavigateBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (validationErrors.hasErrors) {
                    StatusBanner(
                        tone = BannerTone.ERROR,
                        title = tr(locale, "Periksa Data Masukan", "Check Required Fields"),
                        message = tr(
                            locale,
                            "Perbaiki kolom yang bertanda kesalahan sebelum menyimpan catatan.",
                            "Please fix the highlighted fields before saving the measurement log."
                        )
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (validationErrors.titleError != null) {
                            validationErrors = validationErrors.copy(titleError = null)
                        }
                    },
                    label = { Text(tr(locale, "Judul Pengukuran *", "Measurement Title *")) },
                    isError = validationErrors.titleError != null,
                    supportingText = validationErrors.titleError?.let { err -> { Text(err) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("measurement_title_input")
                )

                OutlinedTextField(
                    value = activityName,
                    onValueChange = { activityName = it },
                    label = { Text(tr(locale, "Nama Kegiatan / Praktikum (Opsional)", "Activity / Lab Name (Optional)")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("measurement_activity_input")
                )

                OutlinedTextField(
                    value = objectName,
                    onValueChange = { objectName = it },
                    label = { Text(tr(locale, "Nama Objek / Benda Uji (Opsional)", "Object / Specimen Name (Optional)")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("measurement_object_input")
                )

                // Date Picker Row
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("measurement_date_picker_button")
                ) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${tr(locale, "Tanggal Pengukuran", "Measurement Date")}: ${formatMeasurementDate(dateEpochMillis, locale)}")
                }

                // Category Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    val activeField = selectedCategoryId?.let { EngineeringField.fromId(it) }
                    OutlinedButton(
                        onClick = { showCategoryMenu = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("measurement_category_button")
                    ) {
                        Text(
                            text = if (activeField != null) {
                                "${tr(locale, "Bidang Teknik", "Engineering Field")}: ${activeField.label(locale)}"
                            } else {
                                tr(locale, "Bidang Teknik: Tidak Dipilih (Opsional)", "Engineering Field: None (Optional)")
                            }
                        )
                    }
                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = { showCategoryMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(tr(locale, "Tidak ada / Umum", "None / Unspecified")) },
                            onClick = {
                                selectedCategoryId = null
                                showCategoryMenu = false
                            }
                        )
                        EngineeringField.entries.forEach { field ->
                            DropdownMenuItem(
                                text = { Text(field.label(locale)) },
                                onClick = {
                                    selectedCategoryId = field.id
                                    showCategoryMenu = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(tr(locale, "Catatan Tambahan (Opsional)", "Notes (Optional)")) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("measurement_notes_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(locale, "Baris Data Pengukuran (${entryDrafts.size})", "Measurement Rows (${entryDrafts.size})"),
                        style = MaterialTheme.typography.titleMedium
                    )
                    FilledTonalButton(
                        onClick = {
                            val previous = entryDrafts.lastOrNull()
                            entryDrafts = entryDrafts + MeasurementEntryDraft(
                                id = UUID.randomUUID().toString(),
                                label = previous?.label.orEmpty(),
                                unit = previous?.unit.orEmpty()
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("measurement_add_row_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr(locale, "Tambah Baris", "Add Row"))
                    }
                }

                if (entryDrafts.isEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tr(
                                locale,
                                "Log kosong diizinkan. Anda dapat menyimpan sekarang lalu menambahkan baris pengukuran nanti, atau tekan 'Tambah Baris' di atas.",
                                "Empty logs are allowed. You can save now and add rows later, or tap 'Add Row' above."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                entryDrafts.forEachIndexed { idx, draft ->
                    val rowErr = validationErrors.entryErrors[draft.id]
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (rowErr?.hasError == true) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("entry_row_card_$idx")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(locale, "Pengukuran #${idx + 1}", "Measurement #${idx + 1}"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(
                                    onClick = { pendingDeleteRowId = draft.id },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("entry_delete_$idx")
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = tr(locale, "Hapus baris", "Remove row"),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = draft.label,
                                onValueChange = { newLabel ->
                                    entryDrafts = entryDrafts.map {
                                        if (it.id == draft.id) it.copy(label = newLabel) else it
                                    }
                                },
                                label = { Text(tr(locale, "Label Parameter *", "Parameter Label *")) },
                                placeholder = { Text(tr(locale, "mis. Tegangan, Panjang las", "e.g. Voltage, Weld length")) },
                                isError = rowErr?.labelError != null,
                                supportingText = rowErr?.labelError?.let { err -> { Text(err) } },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("entry_label_$idx")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = draft.valueText,
                                    onValueChange = { newValue ->
                                        entryDrafts = entryDrafts.map {
                                            if (it.id == draft.id) it.copy(valueText = newValue) else it
                                        }
                                    },
                                    label = { Text(tr(locale, "Nilai *", "Value *")) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    isError = rowErr?.valueError != null,
                                    supportingText = rowErr?.valueError?.let { err -> { Text(err) } },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("entry_value_$idx")
                                )
                                OutlinedTextField(
                                    value = draft.unit,
                                    onValueChange = { newUnit ->
                                        entryDrafts = entryDrafts.map {
                                            if (it.id == draft.id) it.copy(unit = newUnit) else it
                                        }
                                    },
                                    label = { Text(tr(locale, "Satuan *", "Unit *")) },
                                    isError = rowErr?.unitError != null,
                                    supportingText = rowErr?.unitError?.let { err -> { Text(err) } },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.75f)
                                        .testTag("entry_unit_$idx")
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                commonMeasurementUnits.forEach { u ->
                                    AssistChip(
                                        onClick = {
                                            entryDrafts = entryDrafts.map {
                                                if (it.id == draft.id) it.copy(unit = u) else it
                                            }
                                        },
                                        label = { Text(u) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = draft.notes,
                                onValueChange = { newNotes ->
                                    entryDrafts = entryDrafts.map {
                                        if (it.id == draft.id) it.copy(notes = newNotes) else it
                                    }
                                },
                                label = { Text(tr(locale, "Catatan Baris (Opsional)", "Row Notes (Optional)")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("measurement_cancel_button")
                    ) {
                        Text(tr(locale, "Batal", "Cancel"))
                    }
                    Button(
                        onClick = {
                            when (
                                val result = MeasurementLogValidator.validateAndBuild(
                                    existingLogId = existingLog?.log?.id,
                                    existingCreatedAt = existingLog?.log?.createdAt,
                                    title = title,
                                    activityName = activityName,
                                    objectName = objectName,
                                    dateEpochMillis = dateEpochMillis,
                                    categoryId = selectedCategoryId,
                                    notes = notes,
                                    entryDrafts = entryDrafts,
                                    locale = locale
                                )
                            ) {
                                is MeasurementLogValidationResult.Invalid -> {
                                    validationErrors = result.errors
                                }
                                is MeasurementLogValidationResult.Valid -> {
                                    onSave(result.log, result.entries)
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .minimumInteractiveComponentSize()
                            .testTag("measurement_save_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(locale, "Simpan", "Save"))
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dateEpochMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { dateEpochMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text(tr(locale, "Pilih", "Select"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(tr(locale, "Batal", "Cancel"))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    pendingDeleteRowId?.let { rowId ->
        val rowIndex = entryDrafts.indexOfFirst { it.id == rowId }
        AlertDialog(
            onDismissRequest = { pendingDeleteRowId = null },
            title = { Text(tr(locale, "Hapus Baris Pengukuran?", "Delete Measurement Row?")) },
            text = {
                Text(
                    tr(
                        locale,
                        "Hapus baris pengukuran #${rowIndex + 1} dari catatan ini?",
                        "Remove measurement row #${rowIndex + 1} from this log?"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        entryDrafts = entryDrafts.filterNot { it.id == rowId }
                        pendingDeleteRowId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_row_button")
                ) {
                    Text(tr(locale, "Hapus", "Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteRowId = null }) {
                    Text(tr(locale, "Batal", "Cancel"))
                }
            }
        )
    }
}
