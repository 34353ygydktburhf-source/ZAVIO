package com.example.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.zavioPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "zavio_ui_prefs")

object ThemePreferences {
    private val KEY_DARK_MODE = booleanPreferencesKey("is_dark_mode")
    private val KEY_APP_LANGUAGE = stringPreferencesKey("app_language")

    fun observeIsDarkMode(context: Context): Flow<Boolean> =
        context.applicationContext.zavioPrefsDataStore.data.map { prefs ->
            prefs[KEY_DARK_MODE] ?: true
        }

    suspend fun setDarkMode(context: Context, isDark: Boolean) {
        context.applicationContext.zavioPrefsDataStore.edit { prefs ->
            prefs[KEY_DARK_MODE] = isDark
        }
    }

    fun observeAppLanguage(context: Context): Flow<String> =
        context.applicationContext.zavioPrefsDataStore.data.map { prefs ->
            prefs[KEY_APP_LANGUAGE] ?: "ar"
        }

    suspend fun setAppLanguage(context: Context, languageCode: String) {
        val safe = if (languageCode == "ar") "ar" else "en"
        context.applicationContext.zavioPrefsDataStore.edit { prefs ->
            prefs[KEY_APP_LANGUAGE] = safe
        }
    }
}
