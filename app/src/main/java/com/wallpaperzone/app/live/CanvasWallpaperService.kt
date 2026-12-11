package com.wallpaperzone.app.live

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder

/**
 * Draws a [LiveScene] at about 30 fps (15 fps in battery saver) and does nothing at all
 * while the wallpaper is hidden.
 */
abstract class CanvasWallpaperService : WallpaperService() {

    protected abstract fun createScene(): LiveScene

    override fun onCreateEngine(): Engine = CanvasEngine(createScene())

    private inner class CanvasEngine(private val scene: LiveScene) : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val frame = Runnable { drawFrame() }
        private var running = false
        private var width = 0
        private var height = 0

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, w: Int, h: Int) {
            super.onSurfaceChanged(holder, format, w, h)
            width = w
            height = h
            if (isVisible) start()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            if (visible) start() else stop()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            stop()
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            stop()
            super.onDestroy()
        }

        private fun start() {
            running = true
            handler.removeCallbacks(frame)
            handler.post(frame)
        }

        private fun stop() {
            running = false
            handler.removeCallbacks(frame)
        }

        private fun drawFrame() {
            if (!running || width == 0) return
            val started = SystemClock.uptimeMillis()
            val holder = surfaceHolder
            val canvas = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) holder.lockHardwareCanvas() else holder.lockCanvas()
            }.getOrNull()
            if (canvas != null) {
                try {
                    scene.draw(canvas, width, height, (SystemClock.elapsedRealtime() % 86_400_000L) / 1000f)
                } finally {
                    runCatching { holder.unlockCanvasAndPost(canvas) }
                }
            }
            val saving = (getSystemService(POWER_SERVICE) as PowerManager).isPowerSaveMode
            val interval = if (saving) 66L else 33L
            handler.postDelayed(frame, (interval - (SystemClock.uptimeMillis() - started)).coerceAtLeast(1L))
        }
    }
}

class ParticlesWallpaperService : CanvasWallpaperService() {
    override fun createScene() = ParticlesScene()
}

class SynthwaveWallpaperService : CanvasWallpaperService() {
    override fun createScene() = SynthwaveScene()
}

class RainWallpaperService : CanvasWallpaperService() {
    override fun createScene() = RainScene()
}

class OrbsWallpaperService : CanvasWallpaperService() {
    override fun createScene() = OrbsScene()
}
