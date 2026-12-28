package com.example.game

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cipherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cipher_recall_prefs"
)

class PreferencesRepository(private val context: Context) {
    private val keyPace = stringPreferencesKey("memorize_pace")
    private val keyTheme = stringPreferencesKey("app_theme")

    val selectedPaceFlow: Flow<MemorizePace> = context.cipherDataStore.data.map { prefs ->
        val raw = prefs[keyPace]
        MemorizePace.entries.firstOrNull { it.name == raw } ?: MemorizePace.BALANCED
    }

    val selectedThemeFlow: Flow<AppTheme> = context.cipherDataStore.data.map { prefs ->
        val raw = prefs[keyTheme]
        AppTheme.entries.firstOrNull { it.name == raw } ?: AppTheme.SUNNY_PAPER
    }

    suspend fun savePace(pace: MemorizePace) {
        context.cipherDataStore.edit { prefs ->
            prefs[keyPace] = pace.name
        }
    }

    suspend fun saveTheme(theme: AppTheme) {
        context.cipherDataStore.edit { prefs ->
            prefs[keyTheme] = theme.name
        }
    }
}
