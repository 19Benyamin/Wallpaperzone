package com.wallpaperzone.app.live

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.service.wallpaper.WallpaperService
import androidx.annotation.RawRes
import androidx.annotation.StringRes
import com.wallpaperzone.app.R

sealed interface LiveSource {
    class Animated(val scene: () -> LiveScene) : LiveSource
    class Video(@RawRes val raw: Int, val thumbUri: String) : LiveSource
}

class LiveItem(
    val id: String,
    @StringRes val title: Int,
    val service: Class<out WallpaperService>,
    val source: LiveSource,
)

val liveItems: List<LiveItem> = listOf(
    LiveItem("particles", R.string.live_particles, ParticlesWallpaperService::class.java, LiveSource.Animated { ParticlesScene() }),
    LiveItem("synthwave", R.string.live_synthwave, SynthwaveWallpaperService::class.java, LiveSource.Animated { SynthwaveScene() }),
    LiveItem("rain", R.string.live_rain, RainWallpaperService::class.java, LiveSource.Animated { RainScene() }),
    LiveItem("orbs", R.string.live_orbs, OrbsWallpaperService::class.java, LiveSource.Animated { OrbsScene() }),
    LiveItem("tunnel", R.string.live_tunnel, TunnelWallpaperService::class.java,
        LiveSource.Video(R.raw.live_tunnel, "file:///android_asset/thumbs/live_tunnel.webp")),
    LiveItem("waves", R.string.live_waves, WavesWallpaperService::class.java,
        LiveSource.Video(R.raw.live_waves, "file:///android_asset/thumbs/live_waves.webp")),
)

/** Opens Android's own preview/apply screen. Returns false if the device has none. */
fun openLiveWallpaperPicker(context: Context, item: LiveItem): Boolean {
    val direct = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
        .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, ComponentName(context, item.service))
    val chooser = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)
    return listOf(direct, chooser).any { runCatching { context.startActivity(it) }.isSuccess }
}
