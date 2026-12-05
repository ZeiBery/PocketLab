package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.localization.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pocketlab_prefs")

class UserPreferencesDataStore(private val context: Context) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val showFormulasExpandedKey = booleanPreferencesKey("show_formulas_expanded")
    private val appLanguageKey = stringPreferencesKey("app_language")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[themeModeKey] ?: ThemeMode.SYSTEM.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    val showFormulasExpanded: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[showFormulasExpandedKey] ?: true
    }

    val appLanguage: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        val raw = prefs[appLanguageKey] ?: AppLanguage.SYSTEM.name
        runCatching { AppLanguage.valueOf(raw) }.getOrDefault(AppLanguage.SYSTEM)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }

    suspend fun setShowFormulasExpanded(expanded: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[showFormulasExpandedKey] = expanded
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[appLanguageKey] = language.name
        }
    }
}
