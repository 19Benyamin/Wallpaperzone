package com.wallpaperzone.app.live

import android.media.MediaPlayer
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import androidx.annotation.RawRes
import com.wallpaperzone.app.R

/** Loops a bundled, silent video. Playback pauses whenever the wallpaper is hidden. */
abstract class VideoWallpaperService : WallpaperService() {

    @get:RawRes
    protected abstract val video: Int

    override fun onCreateEngine(): Engine = VideoEngine()

    private inner class VideoEngine : Engine() {
        private var player: MediaPlayer? = null
        private var prepared = false

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            release()
            val next = MediaPlayer()
            try {
                resources.openRawResourceFd(video).use { next.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                // setSurface, not setDisplay: a wallpaper surface rejects "keep screen on".
                next.setSurface(holder.surface)
                next.isLooping = true
                next.setVolume(0f, 0f)
                next.setOnPreparedListener {
                    prepared = true
                    it.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                    if (isVisible) it.start()
                }
                next.setOnErrorListener { _, _, _ ->
                    release()
                    true
                }
                next.prepareAsync()
                player = next
            } catch (e: Exception) {
                next.release()
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            val current = player ?: return
            if (!prepared) return
            if (visible) current.start() else if (current.isPlaying) current.pause()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            release()
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            release()
            super.onDestroy()
        }

        private fun release() {
            prepared = false
            player?.release()
            player = null
        }
    }
}

class TunnelWallpaperService : VideoWallpaperService() {
    override val video = R.raw.live_tunnel
}

class WavesWallpaperService : VideoWallpaperService() {
    override val video = R.raw.live_waves
}
