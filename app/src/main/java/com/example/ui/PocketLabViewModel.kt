package com.example.ui

import android.app.Application
import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.PocketLabApplication
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppLocale
import com.example.core.localization.LocaleResolver
import com.example.core.localization.tr
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.MeasurementEntryEntity
import com.example.data.local.MeasurementLogEntity
import com.example.data.local.MeasurementLogWithEntries
import com.example.data.models.CalculationFieldItem
import com.example.data.models.ComponentItem
import com.example.data.models.FormulaItem
import com.example.data.models.LearningModuleItem
import com.example.data.repository.BackupPreview
import com.example.data.repository.FavoriteItemTypes
import com.example.data.repository.ReferenceContent
import com.example.domain.model.ToolCatalog
import com.example.domain.model.ToolDescriptor
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

sealed class ReferenceUiState {
    data object Loading : ReferenceUiState()
    data class Success(val content: ReferenceContent) : ReferenceUiState()
    data class Error(val message: String) : ReferenceUiState()
}

sealed class BackupUiState {
    data object Idle : BackupUiState()
    data object Processing : BackupUiState()
    data class ConfirmRestore(val preview: BackupPreview) : BackupUiState()
    data class Success(val message: String) : BackupUiState()
    data class Error(val message: String) : BackupUiState()
}

data class ResolvedFavorite(
    val entity: FavoriteEntity,
    val title: String,
    val subtitle: String,
    val typeLabel: String
)

class PocketLabViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PocketLabApplication
    private val prefs = app.userPreferences
    val historyRepo = app.historyRepository
    private val favoriteRepo = app.favoriteRepository
    private val measurementLogRepo = app.measurementLogRepository
    private val backupRepo = app.backupRepository
    private val referenceRepo = app.referenceRepository

    val themeMode: StateFlow<ThemeMode> = prefs.themeMode.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ThemeMode.SYSTEM
    )

    val appLanguage: StateFlow<AppLanguage> = prefs.appLanguage.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AppLanguage.SYSTEM
    )

    val activeLocale: StateFlow<AppLocale> = appLanguage
        .map { pref -> LocaleResolver.resolve(pref, Locale.getDefault()) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            LocaleResolver.resolve(AppLanguage.SYSTEM, Locale.getDefault())
        )

    val showFormulasExpanded: StateFlow<Boolean> = prefs.showFormulasExpanded.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        true
    )

    val historyItems: StateFlow<List<CalculationHistoryEntity>> = historyRepo.allHistory.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val favorites: StateFlow<List<FavoriteEntity>> = favoriteRepo.allFavorites.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val measurementLogs: StateFlow<List<MeasurementLogWithEntries>> = measurementLogRepo.allLogs.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _referenceState = MutableStateFlow<ReferenceUiState>(ReferenceUiState.Loading)
    val referenceState: StateFlow<ReferenceUiState> = _referenceState.asStateFlow()

    private val _backupState = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
    val backupState: StateFlow<BackupUiState> = _backupState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        loadReferences()
    }

    fun loadReferences() {
        val locale = activeLocale.value
        viewModelScope.launch {
            _referenceState.value = ReferenceUiState.Loading
            referenceRepo.loadAll()
                .onSuccess { _referenceState.value = ReferenceUiState.Success(it) }
                .onFailure {
                    _referenceState.value = ReferenceUiState.Error(
                        it.message ?: tr(locale, "Gagal memuat data referensi luring.", "Failed to load offline reference data.")
                    )
                }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefs.setAppLanguage(language)
        }
    }

    fun setShowFormulasExpanded(expanded: Boolean) {
        viewModelScope.launch { prefs.setShowFormulasExpanded(expanded) }
    }

    fun saveToHistory(
        toolId: String,
        toolName: String,
        inputs: List<CalculationFieldItem>,
        results: List<CalculationFieldItem>,
        notes: String? = null
    ) {
        val locale = activeLocale.value
        viewModelScope.launch {
            historyRepo.saveCalculation(toolId, toolName, inputs, results, notes)
            _snackbarMessage.value = tr(locale, "Disimpan ke Riwayat Perhitungan", "Saved to Calculation History")
        }
    }

    fun deleteHistoryItem(id: Long) {
        val locale = activeLocale.value
        viewModelScope.launch {
            historyRepo.deleteById(id)
            _snackbarMessage.value = tr(locale, "Entri riwayat dihapus", "History entry deleted")
        }
    }

    fun clearAllHistory() {
        val locale = activeLocale.value
        viewModelScope.launch {
            historyRepo.clearAll()
            _snackbarMessage.value = tr(locale, "Semua riwayat perhitungan dihapus", "All calculation history cleared")
        }
    }

    fun toggleFavorite(itemType: String, itemId: String) {
        viewModelScope.launch {
            favoriteRepo.toggleFavorite(itemType, itemId)
        }
    }

    fun saveMeasurementLog(
        log: MeasurementLogEntity,
        entries: List<MeasurementEntryEntity>,
        onComplete: (String) -> Unit = {}
    ) {
        val locale = activeLocale.value
        viewModelScope.launch {
            measurementLogRepo.saveLog(log, entries)
            _snackbarMessage.value = tr(
                locale,
                "Catatan pengukuran tersimpan",
                "Measurement log saved"
            )
            onComplete(log.id)
        }
    }

    fun deleteMeasurementLog(logId: String, onComplete: () -> Unit = {}) {
        val locale = activeLocale.value
        viewModelScope.launch {
            measurementLogRepo.deleteLog(logId)
            _snackbarMessage.value = tr(
                locale,
                "Catatan pengukuran dihapus",
                "Measurement log deleted"
            )
            onComplete()
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun exportBackup(contentResolver: ContentResolver, uri: Uri) {
        val locale = activeLocale.value
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing
            backupRepo.exportToUri(contentResolver, uri, BuildConfig.VERSION_NAME, locale)
                .onSuccess {
                    _backupState.value = BackupUiState.Success(
                        tr(
                            locale,
                            "Cadangan berhasil diekspor (JSON UTF-8, schemaVersion = 2). Simpan berkas ini di lokasi aman.",
                            "Backup exported successfully (JSON UTF-8, schemaVersion = 2). Store this file securely."
                        )
                    )
                }
                .onFailure {
                    _backupState.value = BackupUiState.Error(
                        it.message ?: tr(locale, "Gagal mengekspor berkas cadangan.", "Failed to export backup file.")
                    )
                }
        }
    }

    fun prepareRestore(contentResolver: ContentResolver, uri: Uri) {
        val locale = activeLocale.value
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing
            backupRepo.readAndValidateFromUri(contentResolver, uri, locale)
                .onSuccess { preview ->
                    _backupState.value = BackupUiState.ConfirmRestore(preview)
                }
                .onFailure {
                    _backupState.value = BackupUiState.Error(
                        it.message ?: tr(locale, "Validasi cadangan gagal.", "Backup validation failed.")
                    )
                }
        }
    }

    fun confirmRestore() {
        val current = _backupState.value
        if (current !is BackupUiState.ConfirmRestore) return
        val locale = activeLocale.value
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing
            backupRepo.restoreAtomically(current.preview)
                .onSuccess {
                    _backupState.value = BackupUiState.Success(
                        tr(
                            locale,
                            "Pemulihan selesai: ${current.preview.historyCount} riwayat, ${current.preview.favoritesCount} favorit, dan ${current.preview.measurementLogsCount} catatan pengukuran dipulihkan.",
                            "Restore complete: ${current.preview.historyCount} history entries, ${current.preview.favoritesCount} favorites, and ${current.preview.measurementLogsCount} measurement logs restored."
                        )
                    )
                }
                .onFailure {
                    _backupState.value = BackupUiState.Error(
                        tr(
                            locale,
                            "Pemulihan gagal dan data lokal tetap aman: ${it.message}",
                            "Restore failed and local data was preserved: ${it.message}"
                        )
                    )
                }
        }
    }

    fun dismissBackupState() {
        _backupState.value = BackupUiState.Idle
    }

    fun resolveFavorites(
        favoriteList: List<FavoriteEntity>,
        content: ReferenceContent?,
        locale: AppLocale
    ): List<ResolvedFavorite> {
        return favoriteList.mapNotNull { fav ->
            when (fav.itemType) {
                FavoriteItemTypes.TOOL -> {
                    val tool: ToolDescriptor = ToolCatalog.findById(fav.itemId) ?: return@mapNotNull null
                    ResolvedFavorite(fav, tool.title(locale), tool.category.title(locale), tr(locale, "Alat", "Tool"))
                }
                FavoriteItemTypes.FORMULA -> {
                    val formula: FormulaItem = content?.formulas?.find { it.id == fav.itemId } ?: return@mapNotNull null
                    ResolvedFavorite(fav, formula.title(locale), formula.expression, tr(locale, "Rumus", "Formula"))
                }
                FavoriteItemTypes.COMPONENT -> {
                    val comp: ComponentItem = content?.components?.find { it.id == fav.itemId } ?: return@mapNotNull null
                    ResolvedFavorite(fav, comp.name(locale), comp.category(locale), tr(locale, "Komponen", "Component"))
                }
                FavoriteItemTypes.MODULE -> {
                    val mod: LearningModuleItem = content?.learningModules?.find { it.id == fav.itemId } ?: return@mapNotNull null
                    ResolvedFavorite(fav, mod.title(locale), mod.domain(locale), tr(locale, "Modul", "Module"))
                }
                else -> null
            }
        }
    }
}
