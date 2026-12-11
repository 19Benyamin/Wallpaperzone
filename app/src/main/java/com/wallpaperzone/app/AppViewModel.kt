package com.wallpaperzone.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wallpaperzone.app.data.ThemeMode
import com.wallpaperzone.app.data.UserData
import com.wallpaperzone.app.domain.Catalog
import com.wallpaperzone.app.domain.Wallpaper
import com.wallpaperzone.app.wallpaper.WallpaperTarget
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as WallpaperZoneApp
    val actions = app.wallpaperActions

    private val _catalog = MutableStateFlow<Catalog?>(null)
    val catalog: StateFlow<Catalog?> = _catalog.asStateFlow()
    private val _loadFailed = MutableStateFlow(false)
    val loadFailed: StateFlow<Boolean> = _loadFailed.asStateFlow()

    val user: StateFlow<UserData> =
        app.userDataRepository.data.stateIn(viewModelScope, SharingStarted.Eagerly, UserData())

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _loadFailed.value = false
            runCatching { app.catalogRepository.load() }
                .onSuccess { _catalog.value = it }
                .onFailure { _loadFailed.value = true }
        }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch { app.userDataRepository.toggleFavorite(id) }
    }

    fun recordUse(id: String) {
        viewModelScope.launch { app.userDataRepository.recordUse(id) }
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { app.userDataRepository.setTheme(mode) }
    }

    /** Runs in the view model scope so leaving the screen cannot cancel a half-finished write. */
    suspend fun apply(wallpaper: Wallpaper, target: WallpaperTarget): Result<Unit> =
        viewModelScope.async {
            runCatching {
                actions.apply(wallpaper, target)
                app.userDataRepository.recordUse(wallpaper.id)
            }
        }.await()

    /** Success(true) = saved now, Success(false) = it was already in the gallery. */
    suspend fun download(wallpaper: Wallpaper): Result<Boolean> =
        viewModelScope.async {
            runCatching {
                val existing = user.value.downloads[wallpaper.id]
                if (existing != null && actions.exists(existing)) {
                    false
                } else {
                    app.userDataRepository.setDownload(wallpaper.id, actions.download(wallpaper))
                    app.userDataRepository.recordUse(wallpaper.id)
                    true
                }
            }
        }.await()

    fun deleteDownload(id: String) {
        viewModelScope.launch {
            user.value.downloads[id]?.let { actions.delete(it) }
            app.userDataRepository.setDownload(id, null)
        }
    }

    fun forgetMissingDownloads() {
        viewModelScope.launch {
            user.value.downloads.forEach { (id, ref) ->
                if (!actions.exists(ref)) app.userDataRepository.setDownload(id, null)
            }
        }
    }
}
