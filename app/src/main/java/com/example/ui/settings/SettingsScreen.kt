package com.example.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppLocale
import com.example.core.localization.tr
import com.example.data.local.PocketLabDatabase
import com.example.ui.BackupUiState
import com.example.ui.components.BannerTone
import com.example.ui.components.PocketLabTopBar
import com.example.ui.components.StatusBanner
import com.example.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    appLanguage: AppLanguage,
    activeLocale: AppLocale,
    showFormulasExpanded: Boolean,
    historyCount: Int,
    favoritesCount: Int,
    measurementLogsCount: Int = 0,
    backupState: BackupUiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAppLanguage: (AppLanguage) -> Unit,
    onSetShowFormulasExpanded: (Boolean) -> Unit,
    onClearAllHistory: () -> Unit,
    onExportBackupUri: (Uri) -> Unit,
    onRestoreBackupUri: (Uri) -> Unit,
    onConfirmRestore: () -> Unit,
    onDismissBackupState: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val locale = activeLocale
    var showClearDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportBackupUri(uri)
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onRestoreBackupUri(uri)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = tr(locale, "Pengaturan & Cadangan", "Settings & Backup"),
            subtitle = tr(locale, "Bahasa, tema, data lokal & cadangan JSON", "Language, theme, local data & JSON backup"),
            onNavigateBack = onNavigateBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Language & Appearance
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(tr(locale, "Tampilan & Preferensi", "Appearance & Preferences"), style = MaterialTheme.typography.titleMedium)

                        Text(
                            text = tr(locale, "Bahasa Aplikasi / Language", "Language / Bahasa Aplikasi"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            AppLanguage.entries.forEachIndexed { idx, lang ->
                                val label = when (lang) {
                                    AppLanguage.SYSTEM -> tr(locale, "Sistem", "System")
                                    AppLanguage.INDONESIAN -> "Indonesia"
                                    AppLanguage.ENGLISH -> "English"
                                }
                                SegmentedButton(
                                    selected = appLanguage == lang,
                                    onClick = { onSetAppLanguage(lang) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, AppLanguage.entries.size),
                                    modifier = Modifier.testTag("lang_option_${lang.name.lowercase()}")
                                ) {
                                    Text(label, maxLines = 1)
                                }
                            }
                        }
                        Text(
                            text = tr(
                                locale,
                                "Bahasa aktif: ${if (locale == AppLocale.ID) "Bahasa Indonesia" else "English"}. Bahasa perangkat lain otomatis memakai Bahasa Indonesia.",
                                "Active language: ${if (locale == AppLocale.ID) "Bahasa Indonesia" else "English"}. Unsupported device locales fall back to Bahasa Indonesia."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(tr(locale, "Tema Aplikasi", "App Theme"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ThemeMode.entries.forEachIndexed { idx, mode ->
                                SegmentedButton(
                                    selected = themeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size),
                                    modifier = Modifier.testTag("theme_option_${mode.name.lowercase()}")
                                ) {
                                    Text(mode.label(locale))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(locale, "Tampilkan Rumus & Catatan di Hasil", "Show Formula & Notes in Results"),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = tr(
                                        locale,
                                        "Tampilkan rumus di bawah hasil perhitungan kalkulator.",
                                        "Display underlying formulas below calculation results."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = showFormulasExpanded,
                                onCheckedChange = onSetShowFormulasExpanded
                            )
                        }
                    }
                }

                // Full Backup & Restore (JSON UTF-8, schemaVersion = 2, max 5 MB; backward-compatible with v1)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(tr(locale, "Cadangan & Pemulihan Lengkap", "Full Backup & Restore"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = tr(
                                locale,
                                "Ekspor semua riwayat ($historyCount), favorit ($favoritesCount), dan catatan pengukuran ($measurementLogsCount) ke JSON UTF-8 (maks 5 MB, schemaVersion = 2; tetap kompatibel memulihkan cadangan v1).",
                                "Export all saved history ($historyCount), favorites ($favoritesCount), and measurement logs ($measurementLogsCount) to UTF-8 JSON (max 5 MB, schemaVersion = 2; also restores v1 backups)."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (backupState is BackupUiState.Processing) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        if (backupState is BackupUiState.Success) {
                            StatusBanner(
                                BannerTone.SUCCESS,
                                tr(locale, "Operasi Cadangan Berhasil", "Backup Operation Complete"),
                                backupState.message
                            )
                        }
                        if (backupState is BackupUiState.Error) {
                            StatusBanner(
                                BannerTone.ERROR,
                                tr(locale, "Operasi Cadangan Gagal", "Backup Operation Failed"),
                                backupState.message
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    exportLauncher.launch("pocketlab_backup_v2.json")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("full_backup_button")
                            ) {
                                Icon(Icons.Filled.CloudDownload, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(tr(locale, "Cadangkan", "Full Backup"))
                            }
                            FilledTonalButton(
                                onClick = {
                                    restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("restore_backup_button")
                            ) {
                                Icon(Icons.Filled.Restore, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(tr(locale, "Pulihkan", "Restore"))
                            }
                        }
                    }
                }

                // Local Data Management
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr(locale, "Penyimpanan Data Lokal", "Local Data Storage"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = tr(
                                locale,
                                "Riwayat Tersimpan: $historyCount / ${PocketLabDatabase.MAX_HISTORY_ENTRIES} (FIFO)\nFavorit Tersemat: $favoritesCount\nCatatan Pengukuran: $measurementLogsCount\nRiwayat hanya disimpan manual melalui 'Simpan ke Riwayat'.",
                                "Saved History: $historyCount / ${PocketLabDatabase.MAX_HISTORY_ENTRIES} (FIFO)\nPinned Favorites: $favoritesCount\nMeasurement Logs: $measurementLogsCount\nHistory is only saved manually via 'Save to History'."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { showClearDialog = true },
                            enabled = historyCount > 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("settings_clear_history_button")
                        ) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(tr(locale, "Hapus Semua Riwayat", "Clear All History"))
                        }
                    }
                }

                // About PocketLab
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(tr(locale, "Tentang PocketLab", "About PocketLab"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = tr(
                                locale,
                                "Versi ${BuildConfig.VERSION_NAME} (Offline-First Dwibahasa ID/EN)",
                                "Version ${BuildConfig.VERSION_NAME} (Offline-First Bilingual ID/EN)"
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = tr(
                                locale,
                                "Laboratorium Teknik di Saku Anda — Hitung. Pahami. Pelajari. Di Mana Saja. Semua perhitungan dan data referensi berjalan 100% lokal tanpa akun atau internet.",
                                "Your Pocket Engineering Laboratory — Calculate. Understand. Learn. Anywhere. All calculations and reference datasets run 100% locally without accounts or internet."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(tr(locale, "Hapus Semua Riwayat?", "Clear All History?")) },
            text = {
                Text(
                    tr(
                        locale,
                        "Tindakan ini akan menghapus permanen seluruh $historyCount entri perhitungan yang tersimpan di perangkat ini.",
                        "This will permanently remove all $historyCount calculation entries stored locally."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllHistory()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(tr(locale, "Hapus Semua", "Clear All"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(tr(locale, "Batal", "Cancel"))
                }
            }
        )
    }

    if (backupState is BackupUiState.ConfirmRestore) {
        val preview = backupState.preview
        AlertDialog(
            onDismissRequest = onDismissBackupState,
            title = { Text(tr(locale, "Ganti Data Lokal dengan Cadangan?", "Replace Local Data with Backup?")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBanner(
                        tone = BannerTone.WARNING,
                        title = tr(locale, "Peringatan: Strategi Penggantian", "Warning: Replace Strategy"),
                        message = tr(
                            locale,
                            "Seluruh riwayat ($historyCount), favorit ($favoritesCount), dan catatan pengukuran ($measurementLogsCount) lokal saat ini akan diganti secara atomik.",
                            "All current local history ($historyCount), favorites ($favoritesCount), and measurement logs ($measurementLogsCount) will be replaced atomically."
                        )
                    )
                    Text(
                        text = tr(
                            locale,
                            "Ringkasan Cadangan (v${preview.schemaVersion}):\n• Entri riwayat: ${preview.historyCount}\n• Favorit: ${preview.favoritesCount}\n• Catatan pengukuran: ${preview.measurementLogsCount} (${preview.measurementEntriesCount} baris)\n• Diekspor pada: ${preview.exportedAt}\n• Versi aplikasi: ${preview.appVersion}",
                            "Backup Summary (v${preview.schemaVersion}):\n• History entries: ${preview.historyCount}\n• Favorites: ${preview.favoritesCount}\n• Measurement logs: ${preview.measurementLogsCount} (${preview.measurementEntriesCount} rows)\n• Exported at: ${preview.exportedAt}\n• App version: ${preview.appVersion}"
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmRestore,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_restore_button")
                ) {
                    Text(tr(locale, "Ganti & Pulihkan", "Replace & Restore"))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissBackupState) {
                    Text(tr(locale, "Batal", "Cancel"))
                }
            }
        )
    }
}
