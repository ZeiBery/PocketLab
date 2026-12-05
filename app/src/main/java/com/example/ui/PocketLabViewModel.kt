package com.example.ui

import android.app.Application
import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.PocketLabApplication
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.FavoriteEntity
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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
    private val backupRepo = app.backupRepository
    private val referenceRepo = app.referenceRepository

    val themeMode: StateFlow<ThemeMode> = prefs.themeMode.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ThemeMode.SYSTEM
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
        viewModelScope.launch {
            _referenceState.value = ReferenceUiState.Loading
            referenceRepo.loadAll()
                .onSuccess { _referenceState.value = ReferenceUiState.Success(it) }
                .onFailure {
                    _referenceState.value = ReferenceUiState.Error(
                        it.message ?: "Failed to load offline reference data."
                    )
                }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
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
        viewModelScope.launch {
            historyRepo.saveCalculation(toolId, toolName, inputs, results, notes)
            _snackbarMessage.value = "Saved to Calculation History"
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyRepo.deleteById(id)
            _snackbarMessage.value = "History entry deleted"
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyRepo.clearAll()
            _snackbarMessage.value = "All calculation history cleared"
        }
    }

    fun toggleFavorite(itemType: String, itemId: String) {
        viewModelScope.launch {
            favoriteRepo.toggleFavorite(itemType, itemId)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun exportBackup(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing
            backupRepo.exportToUri(contentResolver, uri, BuildConfig.VERSION_NAME)
                .onSuccess {
                    _backupState.value = BackupUiState.Success(
                        "Backup exported successfully (JSON UTF-8, schemaVersion = 1). Store this file securely."
                    )
                }
                .onFailure {
                    _backupState.value = BackupUiState.Error(
                        it.message ?: "Failed to export backup file."
                    )
                }
        }
    }

    fun prepareRestore(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing
            backupRepo.readAndValidateFromUri(contentResolver, uri)
                .onSuccess { preview ->
                    _backupState.value = BackupUiState.ConfirmRestore(preview)
                }
                .onFailure {
                    _backupState.value = BackupUiState.Error(
                        it.message ?: "Backup validation failed."
                    )
                }
        }
    }

    fun confirmRestore() {
        val current = _backupState.value
        if (current !is BackupUiState.ConfirmRestore) return
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing
            backupRepo.restoreAtomically(current.preview)
                .onSuccess {
                    _backupState.value = BackupUiState.Success(
                        "Restore complete: ${current.preview.historyCount} history entries and ${current.preview.favoritesCount} favorites restored."
                    )
                }
                .onFailure {
                    _backupState.value = BackupUiState.Error(
                        "Restore failed and local data was preserved: ${it.message}"
                    )
                }
        }
    }

    fun dismissBackupState() {
        _backupState.value = BackupUiState.Idle
    }

    fun resolveFavorites(
        favoriteList: List<FavoriteEntity>,
        content: ReferenceContent?
    ): List<ResolvedFavorite> {
        return favoriteList.mapNotNull { fav ->
            when (fav.itemType) {
                FavoriteItemTypes.TOOL -> {
                    val tool: ToolDescriptor = ToolCatalog.findById(fav.itemId) ?: return@mapNotNull null
                    ResolvedFavorite(fav, tool.title, tool.category.title, "Tool")
                }
                FavoriteItemTypes.FORMULA -> {
                    val formula: FormulaItem = content?.formulas?.find { it.id == fav.itemId } ?: return@mapNotNull null
                    ResolvedFavorite(fav, formula.title, formula.expression, "Formula")
                }
                FavoriteItemTypes.COMPONENT -> {
                    val comp: ComponentItem = content?.components?.find { it.id == fav.itemId } ?: return@mapNotNull null
                    ResolvedFavorite(fav, comp.name, comp.category, "Component")
                }
                FavoriteItemTypes.MODULE -> {
                    val mod: LearningModuleItem = content?.learningModules?.find { it.id == fav.itemId } ?: return@mapNotNull null
                    ResolvedFavorite(fav, mod.title, mod.domain, "Module")
                }
                else -> null
            }
        }
    }
}
