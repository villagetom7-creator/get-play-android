package com.getplay.movies.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode {
    DARK, LIGHT, SYSTEM
}

private val Context.dataStore by preferencesDataStore(name = "getplay_settings")

class SettingsDataStore(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val preMovieIntroKey = booleanPreferencesKey("pre_movie_intro")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        when (prefs[themeKey]) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.SYSTEM.name -> ThemeMode.SYSTEM
            else -> ThemeMode.DARK
        }
    }

    val preMovieIntroEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[preMovieIntroKey] ?: true
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[themeKey] = mode.name }
    }

    suspend fun setPreMovieIntroEnabled(enabled: Boolean) {
        context.dataStore.edit { it[preMovieIntroKey] = enabled }
    }
}
