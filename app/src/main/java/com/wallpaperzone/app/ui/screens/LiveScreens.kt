package com.wallpaperzone.app.ui.screens

import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.wallpaperzone.app.R
import com.wallpaperzone.app.live.LiveItem
import com.wallpaperzone.app.live.LiveSource
import com.wallpaperzone.app.live.liveItems
import com.wallpaperzone.app.live.openLiveWallpaperPicker
import com.wallpaperzone.app.ui.ThumbImage
import com.wallpaperzone.app.ui.neonBorder
import kotlinx.coroutines.launch

@Composable
fun LiveListScreen(onOpen: (String) -> Unit) {
    val animated = liveItems.filter { it.source is LiveSource.Animated }
    val video = liveItems.filter { it.source is LiveSource.Video }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(stringResource(R.string.tab_live), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        item(span = { GridItemSpan(maxLineSpan) }) { Text(stringResource(R.string.live_section_animated), style = MaterialTheme.typography.titleMedium) }
        items(animated, key = { it.id }) { LiveCard(it, onOpen) }
        item(span = { GridItemSpan(maxLineSpan) }) { Text(stringResource(R.string.live_section_video), style = MaterialTheme.typography.titleMedium) }
        items(video, key = { it.id }) { LiveCard(it, onOpen) }
    }
}

@Composable
private fun LiveCard(item: LiveItem, onOpen: (String) -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Box(Modifier.aspectRatio(0.5f).clip(shape).neonBorder(shape).clickable { onOpen(item.id) }) {
        when (val source = item.source) {
            is LiveSource.Animated -> {
                // One still frame, drawn once; the card never runs an animation loop.
                val scene = remember { source.scene() }
                Canvas(Modifier.fillMaxSize()) {
                    drawIntoCanvas { scene.draw(it.nativeCanvas, size.width.toInt(), size.height.toInt(), 6f) }
                }
            }
            is LiveSource.Video -> ThumbImage(source.thumbUri, null, Modifier.fillMaxSize())
        }
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
                .padding(10.dp).padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.PlayCircle, null, tint = Color.White)
            Text(
                stringResource(item.title), Modifier.padding(start = 6.dp), color = Color.White,
                maxLines = 1, style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
fun LiveDetailScreen(id: String, onBack: () -> Unit) {
    val item = liveItems.firstOrNull { it.id == id }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    if (item == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        when (val source = item.source) {
            is LiveSource.Animated -> AnimatedPreview(remember(item.id) { source.scene() })
            is LiveSource.Video -> VideoPreview(source.raw, Modifier.fillMaxSize())
        }
        Row(
            Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xAA000000), Color.Transparent)))
                .statusBarsPadding().padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = Color.White)
            }
            Text(stringResource(item.title), color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD000000))))
                .navigationBarsPadding().padding(16.dp).padding(top = 24.dp),
        ) {
            SnackbarHost(snackbar)
            Text(
                stringResource(R.string.live_battery_note), color = Color(0xFFD8B4FE),
                style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 8.dp),
            )
            Button(
                onClick = {
                    if (!openLiveWallpaperPicker(context, item)) {
                        scope.launch { snackbar.showSnackbar(context.getString(R.string.msg_live_unsupported)) }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text(stringResource(R.string.apply_live)) }
        }
    }
}

@Composable
private fun AnimatedPreview(scene: com.wallpaperzone.app.live.LiveScene) {
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(scene) {
        val start = androidx.compose.runtime.withFrameNanos { it }
        while (true) androidx.compose.runtime.withFrameNanos { time = (it - start) / 1_000_000_000f }
    }
    Canvas(Modifier.fillMaxSize()) {
        val t = time // read here so only drawing is invalidated per frame
        drawIntoCanvas { scene.draw(it.nativeCanvas, size.width.toInt(), size.height.toInt(), t) }
    }
}

private class PlayerHolder {
    var player: MediaPlayer? = null
    var surface: Surface? = null
    var prepared = false

    fun release() {
        prepared = false
        player?.release()
        player = null
        surface?.release()
        surface = null
    }
}

@Composable
private fun VideoPreview(raw: Int, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val holder = remember { PlayerHolder() }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            val p = holder.player
            if (p != null && holder.prepared) {
                if (event == Lifecycle.Event.ON_PAUSE && p.isPlaying) p.pause()
                if (event == Lifecycle.Event.ON_RESUME && !p.isPlaying) p.start()
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            holder.release()
        }
    }
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(st: android.graphics.SurfaceTexture, w: Int, h: Int) {
                        holder.release()
                        val surface = Surface(st)
                        val mp = MediaPlayer()
                        try {
                            mp.setDataSource(context, Uri.parse("android.resource://${context.packageName}/$raw"))
                            mp.setSurface(surface)
                            mp.isLooping = true
                            mp.setVolume(0f, 0f)
                            mp.setOnPreparedListener {
                                holder.prepared = true
                                it.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                                it.start()
                            }
                            mp.setOnErrorListener { _, _, _ -> true }
                            mp.prepareAsync()
                            holder.player = mp
                            holder.surface = surface
                        } catch (e: Exception) {
                            mp.release()
                            surface.release()
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(st: android.graphics.SurfaceTexture, w: Int, h: Int) = Unit
                    override fun onSurfaceTextureDestroyed(st: android.graphics.SurfaceTexture): Boolean {
                        holder.release()
                        return true
                    }
                    override fun onSurfaceTextureUpdated(st: android.graphics.SurfaceTexture) = Unit
                }
            }
        },
    )
}
