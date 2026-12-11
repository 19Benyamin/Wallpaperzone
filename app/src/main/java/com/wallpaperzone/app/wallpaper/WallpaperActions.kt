package com.wallpaperzone.app.wallpaper

import android.app.WallpaperManager
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import coil.annotation.ExperimentalCoilApi
import coil.imageLoader
import com.wallpaperzone.app.domain.Wallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

enum class WallpaperTarget { HOME, LOCK, BOTH }

class WallpaperNotAllowedException : Exception()

/** All blocking file and WallpaperManager work, kept off the main thread. */
class WallpaperActions(private val context: Context) {

    suspend fun apply(wallpaper: Wallpaper, target: WallpaperTarget) = withContext(Dispatchers.IO) {
        val manager = WallpaperManager.getInstance(context)
        if (!manager.isWallpaperSupported || !manager.isSetWallpaperAllowed) throw WallpaperNotAllowedException()
        val flags = when (target) {
            WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
            WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
            WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
        }
        val source = decode(wallpaper)
        val cropped = cropToScreen(source)
        try {
            if (manager.setBitmap(cropped, null, true, flags) == 0) throw IOException("setBitmap returned 0")
        } finally {
            if (cropped !== source) cropped.recycle()
            source.recycle()
        }
    }

    private fun decode(wallpaper: Wallpaper): Bitmap =
        context.assets.open(wallpaper.assetPath).use { BitmapFactory.decodeStream(it) }
            ?: throw IOException("Cannot decode ${wallpaper.assetPath}")

    private fun cropToScreen(source: Bitmap): Bitmap {
        val metrics = context.resources.displayMetrics
        val shortSide = minOf(metrics.widthPixels, metrics.heightPixels).toFloat()
        val longSide = maxOf(metrics.widthPixels, metrics.heightPixels).toFloat()
        val ratio = shortSide / longSide
        var width = source.width
        var height = source.height
        if (width.toFloat() / height > ratio) width = (height * ratio).toInt() else height = (width / ratio).toInt()
        width = width.coerceIn(1, source.width)
        height = height.coerceIn(1, source.height)
        return Bitmap.createBitmap(source, (source.width - width) / 2, (source.height - height) / 2, width, height)
    }

    /** Saves a JPEG into Pictures/WallpaperZone and returns a reference for later deletion. */
    suspend fun download(wallpaper: Wallpaper): String = withContext(Dispatchers.IO) {
        val bitmap = decode(wallpaper)
        try {
            val name = "WallpaperZone_${wallpaper.id}.jpg"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) saveScoped(bitmap, name) else saveLegacy(bitmap, name)
        } finally {
            bitmap.recycle()
        }
    }

    private fun saveScoped(bitmap: Bitmap, name: String): String {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/WallpaperZone")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("MediaStore insert failed")
        try {
            val stream = resolver.openOutputStream(uri) ?: throw IOException("Cannot open $uri")
            stream.use { if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it)) throw IOException("Encode failed") }
            resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
        return uri.toString()
    }

    @Suppress("DEPRECATION")
    private fun saveLegacy(bitmap: Bitmap, name: String): String {
        val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "WallpaperZone")
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("Cannot create $dir")
        val file = File(dir, name)
        file.outputStream().use { if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it)) throw IOException("Encode failed") }
        MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("image/jpeg"), null)
        return file.absolutePath
    }

    /** False when the user removed the file from the gallery. */
    suspend fun exists(reference: String): Boolean = withContext(Dispatchers.IO) {
        if (reference.startsWith("content:")) {
            runCatching { context.contentResolver.openFileDescriptor(Uri.parse(reference), "r")?.use { true } ?: false }
                .getOrDefault(false)
        } else {
            File(reference).exists()
        }
    }

    suspend fun delete(reference: String) {
        withContext(Dispatchers.IO) {
            runCatching {
                if (reference.startsWith("content:")) {
                    context.contentResolver.delete(Uri.parse(reference), null, null)
                } else {
                    File(reference).delete()
                    MediaScannerConnection.scanFile(context, arrayOf(reference), null, null)
                }
            }
        }
    }

    suspend fun shareIntent(wallpaper: Wallpaper): Intent = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "${wallpaper.id}.webp")
        context.assets.open(wallpaper.assetPath).use { input -> file.outputStream().use { input.copyTo(it) } }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/webp"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        Intent.createChooser(send, null)
    }

    suspend fun cacheSize(): Long = withContext(Dispatchers.IO) {
        context.cacheDir.walkBottomUp().filter { it.isFile }.sumOf { it.length() }
    }

    @OptIn(ExperimentalCoilApi::class)
    suspend fun clearCache() {
        withContext(Dispatchers.IO) {
            context.imageLoader.memoryCache?.clear()
            context.imageLoader.diskCache?.clear()
            File(context.cacheDir, "shared").deleteRecursively()
        }
    }
}
