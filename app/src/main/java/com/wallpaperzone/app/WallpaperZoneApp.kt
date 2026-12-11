package com.wallpaperzone.app

import android.app.Application
import com.wallpaperzone.app.data.CatalogRepository
import com.wallpaperzone.app.data.UserDataRepository
import com.wallpaperzone.app.wallpaper.WallpaperActions

/** Small manual dependency container. */
class WallpaperZoneApp : Application() {
    val catalogRepository by lazy { CatalogRepository(this) }
    val userDataRepository by lazy { UserDataRepository(this) }
    val wallpaperActions by lazy { WallpaperActions(this) }
}
