package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vyronDataStore by preferencesDataStore(name = "vyron_ui_prefs")

class ThemeLanguagePrefs(private val context: Context) {
    private val themeKey = stringPreferencesKey("preferred_theme")
    private val langKey = stringPreferencesKey("preferred_lang")

    val preferredTheme: Flow<String> = context.vyronDataStore.data.map { prefs ->
        prefs[themeKey] ?: "system"
    }

    val preferredLanguage: Flow<String> = context.vyronDataStore.data.map { prefs ->
        prefs[langKey] ?: "en"
    }

    suspend fun setTheme(theme: String) {
        context.vyronDataStore.edit { it[themeKey] = theme }
    }

    suspend fun setLanguage(lang: String) {
        context.vyronDataStore.edit { it[langKey] = lang }
    }
}
