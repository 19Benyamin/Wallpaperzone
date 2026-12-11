package com.wallpaperzone.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import com.wallpaperzone.app.AppViewModel
import com.wallpaperzone.app.R
import com.wallpaperzone.app.ui.currentLanguage
import com.wallpaperzone.app.ui.theme.Neon
import com.wallpaperzone.app.wallpaper.WallpaperNotAllowedException
import com.wallpaperzone.app.wallpaper.WallpaperTarget
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewerScreen(vm: AppViewModel, id: String, onBack: () -> Unit) {
    val catalog by vm.catalog.collectAsStateWithLifecycle()
    val user by vm.user.collectAsStateWithLifecycle()
    val wallpaper = catalog?.wallpaper(id)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val language = currentLanguage()
    var busy by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }

    LaunchedEffect(id) { vm.recordUse(id) }

    if (wallpaper == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    fun say(@StringRes message: Int) {
        scope.launch { snackbar.showSnackbar(context.getString(message)) }
    }

    fun startDownload() {
        scope.launch {
            busy = true
            vm.download(wallpaper).fold(
                onSuccess = { saved -> say(if (saved) R.string.msg_downloaded else R.string.msg_already_downloaded) },
                onFailure = { say(R.string.msg_download_failed) },
            )
            busy = false
        }
    }

    val storagePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startDownload() else say(R.string.msg_permission_denied)
    }

    fun download() {
        val needsPermission = Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE) else startDownload()
    }

    fun apply(target: WallpaperTarget) {
        scope.launch {
            busy = true
            vm.apply(wallpaper, target).fold(
                onSuccess = { say(R.string.msg_applied) },
                onFailure = { say(if (it is WallpaperNotAllowedException) R.string.msg_not_allowed else R.string.msg_apply_failed) },
            )
            busy = false
        }
    }

    fun share() {
        scope.launch {
            runCatching { context.startActivity(vm.actions.shareIntent(wallpaper)) }
                .onFailure { say(R.string.msg_share_failed) }
        }
    }

    val favorite = id in user.favorites
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        SubcomposeAsyncImage(
            model = wallpaper.imageUri,
            contentDescription = wallpaper.title(language),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } },
            error = {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.error_loading), color = Color.White)
                }
            },
        )
        Row(
            Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xAA000000), Color.Transparent)))
                .statusBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = Color.White)
            }
            Text(
                wallpaper.title(language), Modifier.weight(1f), color = Color.White, maxLines = 1,
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
            )
            IconButton(onClick = { vm.toggleFavorite(id) }) {
                Icon(
                    if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    stringResource(if (favorite) R.string.unfavorite else R.string.favorite),
                    tint = if (favorite) Neon.Pink else Color.White,
                )
            }
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD000000))))
                .navigationBarsPadding().padding(16.dp).padding(top = 24.dp),
        ) {
            SnackbarHost(snackbar)
            if (busy) {
                LinearProgressIndicator(Modifier.fillMaxWidth().padding(bottom = 12.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { showSheet = true }, enabled = !busy, modifier = Modifier.weight(1f).height(52.dp)) {
                    Icon(Icons.Filled.Wallpaper, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.set_wallpaper))
                }
                FilledTonalIconButton(onClick = ::download, enabled = !busy, modifier = Modifier.height(52.dp)) {
                    Icon(Icons.Filled.Download, stringResource(R.string.download))
                }
                FilledTonalIconButton(onClick = ::share, enabled = !busy, modifier = Modifier.height(52.dp)) {
                    Icon(Icons.Filled.Share, stringResource(R.string.share))
                }
            }
        }
    }

    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }) {
            Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
                Text(
                    stringResource(R.string.set_wallpaper), Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                )
                listOf(
                    Triple(R.string.home_screen, Icons.Filled.Smartphone, WallpaperTarget.HOME),
                    Triple(R.string.lock_screen, Icons.Filled.Lock, WallpaperTarget.LOCK),
                    Triple(R.string.both_screens, Icons.Filled.DoneAll, WallpaperTarget.BOTH),
                ).forEach { (label, icon, target) ->
                    ListItem(
                        headlineContent = { Text(stringResource(label)) },
                        leadingContent = { Icon(icon, null, tint = Neon.Purple) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable {
                            showSheet = false
                            apply(target)
                        },
                    )
                }
            }
        }
    }
}
