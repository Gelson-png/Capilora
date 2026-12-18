package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.capiloraDataStore by preferencesDataStore(name = "capilora_settings")

data class AppPreferences(
    val darkModeEnabled: Boolean = false,
    val dataSaverEnabled: Boolean = true,
    val dailyRemindersEnabled: Boolean = true,
    val compactCardsEnabled: Boolean = false,
    val languageCode: String = "pt"
)

class PreferencesStore(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode_enabled")
        val DATA_SAVER = booleanPreferencesKey("data_saver_enabled")
        val DAILY_REMINDERS = booleanPreferencesKey("daily_reminders_enabled")
        val COMPACT_CARDS = booleanPreferencesKey("compact_cards_enabled")
        val LANGUAGE_CODE = androidx.datastore.preferences.core.stringPreferencesKey("language_code")
    }

    val preferencesFlow: Flow<AppPreferences> = context.capiloraDataStore.data.map { prefs ->
        AppPreferences(
            darkModeEnabled = prefs[Keys.DARK_MODE] ?: false,
            dataSaverEnabled = prefs[Keys.DATA_SAVER] ?: true,
            dailyRemindersEnabled = prefs[Keys.DAILY_REMINDERS] ?: true,
            compactCardsEnabled = prefs[Keys.COMPACT_CARDS] ?: false,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "pt"
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.capiloraDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setDataSaver(enabled: Boolean) {
        context.capiloraDataStore.edit { it[Keys.DATA_SAVER] = enabled }
    }

    suspend fun setDailyReminders(enabled: Boolean) {
        context.capiloraDataStore.edit { it[Keys.DAILY_REMINDERS] = enabled }
    }

    suspend fun setCompactCards(enabled: Boolean) {
        context.capiloraDataStore.edit { it[Keys.COMPACT_CARDS] = enabled }
    }

    suspend fun setLanguageCode(code: String) {
        context.capiloraDataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }
}
