package com.collingstudio.control.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.collingstudio.control.domain.model.AccentChoice
import com.collingstudio.control.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore by preferencesDataStore(name = "colling_settings")

class SettingsStore(private val context: Context) {
    private object Keys {
        val REFRESH = longPreferencesKey("refresh_ms")
        val DARK = booleanPreferencesKey("dark_theme")
        val ACCENT = stringPreferencesKey("accent")
        val BINARY = booleanPreferencesKey("binary_units")
    }

    val settings: Flow<AppSettings> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { p ->
            AppSettings(
                refreshMs = p[Keys.REFRESH] ?: 2000L,
                darkTheme = p[Keys.DARK] ?: true,
                accent = p[Keys.ACCENT]?.let { runCatching { AccentChoice.valueOf(it) }.getOrNull() }
                    ?: AccentChoice.CRIMSON,
                binaryUnits = p[Keys.BINARY] ?: true,
            )
        }

    suspend fun setRefreshMs(v: Long) { context.dataStore.edit { it[Keys.REFRESH] = v } }
    suspend fun setDarkTheme(v: Boolean) { context.dataStore.edit { it[Keys.DARK] = v } }
    suspend fun setAccent(v: AccentChoice) { context.dataStore.edit { it[Keys.ACCENT] = v.name } }
    suspend fun setBinaryUnits(v: Boolean) { context.dataStore.edit { it[Keys.BINARY] = v } }
}
