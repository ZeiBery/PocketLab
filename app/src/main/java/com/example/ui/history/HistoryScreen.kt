package com.example.ui.history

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.PocketLabDatabase
import com.example.data.models.CalculationFieldItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PocketLabTopBar
import com.example.ui.theme.MonoFormulaStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    items: List<CalculationHistoryEntity>,
    parseFields: (String) -> List<CalculationFieldItem>,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    onOpenTool: (String) -> Unit,
    onExploreTools: () -> Unit
) {
    var showClearDialog by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<CalculationHistoryEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = "Calculation History",
            subtitle = "${items.size} / ${PocketLabDatabase.MAX_HISTORY_ENTRIES} saved (FIFO)",
            actions = {
                if (items.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clear_all_history_button")
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear All History")
                    }
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (items.isEmpty()) {
                EmptyStateView(
                    title = "No saved calculations yet",
                    description = "History is saved manually. Press 'Save to History' inside any calculator to keep up to 200 calculations (oldest removed automatically via FIFO).",
                    actionLabel = "Browse Tools",
                    onAction = onExploreTools
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Manual save only • Stores up to 200 entries (FIFO removes oldest when exceeded).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    items(items, key = { it.id }) { entry ->
                        val inputs = remember(entry.inputData) { parseFields(entry.inputData) }
                        val results = remember(entry.resultData) { parseFields(entry.resultData) }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedItem = entry }
                                .testTag("history_card_${entry.id}"),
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
                                    Text(
                                        text = formatTimestamp(entry.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = entry.toolName,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    if (inputs.isNotEmpty()) {
                                        Text(
                                            text = "In: " + inputs.joinToString(" • ") { "${it.label}: ${it.value} ${it.unit}".trim() },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (results.isNotEmpty()) {
                                        Text(
                                            text = results.joinToString(" | ") { "${it.label}: ${it.value} ${it.unit}".trim() },
                                            style = MonoFormulaStyle.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteItem(entry.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_history_${entry.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Delete history entry",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear All History?") },
            text = {
                Text("This will permanently delete all ${items.size} saved calculation entries from this device. This action cannot be undone unless you have a JSON backup.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAll()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_clear_all_history")
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    selectedItem?.let { detail ->
        val inputs = remember(detail.inputData) { parseFields(detail.inputData) }
        val results = remember(detail.resultData) { parseFields(detail.resultData) }
        AlertDialog(
            onDismissRequest = { selectedItem = null },
            title = { Text(detail.toolName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Saved: ${formatTimestamp(detail.createdAt)}", style = MaterialTheme.typography.labelSmall)
                    Text("Inputs", style = MaterialTheme.typography.titleSmall)
                    inputs.forEach { field ->
                        Text("• ${field.label}: ${field.value} ${field.unit}".trim(), style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Results", style = MaterialTheme.typography.titleSmall)
                    results.forEach { field ->
                        Text("• ${field.label}: ${field.value} ${field.unit}".trim(), style = MonoFormulaStyle)
                    }
                    if (!detail.notes.isNullOrBlank()) {
                        Text("Notes", style = MaterialTheme.typography.titleSmall)
                        Text(detail.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val toolId = detail.toolId
                    selectedItem = null
                    onOpenTool(toolId)
                }) {
                    Text("Open Calculator")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedItem = null }) {
                    Text("Close")
                }
            }
        )
    }
}

private fun formatTimestamp(epochMs: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return sdf.format(Date(epochMs))
}
