package com.wallpaperzone.app.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.userStore by preferencesDataStore(name = "user")

enum class ThemeMode { NEON, AMOLED, LIGHT }

data class UserData(
    val favorites: Set<String> = emptySet(),
    /** Wallpaper id to the saved file reference (content URI, or file path before Android 10). */
    val downloads: Map<String, String> = emptyMap(),
    val usage: Map<String, Int> = emptyMap(),
    val theme: ThemeMode = ThemeMode.NEON,
)

class UserDataRepository(private val context: Context) {
    private val favoritesKey = stringSetPreferencesKey("favorites")
    private val downloadsKey = stringSetPreferencesKey("downloads")
    private val themeKey = stringPreferencesKey("theme")
    private val usagePrefix = "usage_"

    val data: Flow<UserData> = context.userStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it.toUserData() }

    private fun Preferences.toUserData() = UserData(
        favorites = this[favoritesKey].orEmpty(),
        downloads = this[downloadsKey].orEmpty().associate { it.substringBefore('\n') to it.substringAfter('\n') },
        usage = asMap().entries
            .filter { it.key.name.startsWith(usagePrefix) }
            .associate { it.key.name.removePrefix(usagePrefix) to (it.value as Int) },
        theme = ThemeMode.entries.firstOrNull { it.name == this[themeKey] } ?: ThemeMode.NEON,
    )

    suspend fun toggleFavorite(id: String) {
        context.userStore.edit {
            val current = it[favoritesKey].orEmpty()
            it[favoritesKey] = if (id in current) current - id else current + id
        }
    }

    suspend fun setDownload(id: String, reference: String?) {
        context.userStore.edit {
            val others = it[downloadsKey].orEmpty().filterNot { e -> e.substringBefore('\n') == id }.toSet()
            it[downloadsKey] = if (reference == null) others else others + "$id\n$reference"
        }
    }

    suspend fun recordUse(id: String) {
        context.userStore.edit {
            val key = intPreferencesKey(usagePrefix + id)
            it[key] = (it[key] ?: 0) + 1
        }
    }

    suspend fun setTheme(mode: ThemeMode) {
        context.userStore.edit { it[themeKey] = mode.name }
    }
}
