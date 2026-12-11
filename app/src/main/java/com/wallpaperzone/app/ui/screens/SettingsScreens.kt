package com.wallpaperzone.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.text.format.Formatter
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wallpaperzone.app.AppViewModel
import com.wallpaperzone.app.BuildConfig
import com.wallpaperzone.app.R
import com.wallpaperzone.app.data.ThemeMode
import com.wallpaperzone.app.ui.EmptyState
import com.wallpaperzone.app.ui.ThumbImage
import com.wallpaperzone.app.ui.currentLanguage
import com.wallpaperzone.app.ui.neonBorder
import kotlinx.coroutines.launch

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth().neonBorder(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
fun SettingsScreen(vm: AppViewModel, onOpenDownloads: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user by vm.user.collectAsStateWithLifecycle()
    val language = currentLanguage()
    var showPrivacy by remember { mutableStateOf(false) }
    var cacheBytes by remember { mutableLongStateOf(-1L) }
    var noMailApp by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { cacheBytes = vm.actions.cacheSize() }
    val info = remember { context.packageManager.getPackageInfo(context.packageName, 0) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(stringResource(R.string.tab_settings), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        SettingsCard(stringResource(R.string.language)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(language == "fa", { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fa")) }, { Text("فارسی") })
                FilterChip(language == "en", { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en")) }, { Text("English") })
            }
        }
        SettingsCard(stringResource(R.string.theme)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(user.theme == ThemeMode.NEON, { vm.setTheme(ThemeMode.NEON) }, { Text(stringResource(R.string.theme_neon)) })
                FilterChip(user.theme == ThemeMode.AMOLED, { vm.setTheme(ThemeMode.AMOLED) }, { Text(stringResource(R.string.theme_amoled)) })
                FilterChip(user.theme == ThemeMode.LIGHT, { vm.setTheme(ThemeMode.LIGHT) }, { Text(stringResource(R.string.theme_light)) })
            }
        }
        SettingsCard(stringResource(R.string.storage)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.cache_size, if (cacheBytes < 0) "…" else Formatter.formatShortFileSize(context, cacheBytes)),
                    Modifier.weight(1f),
                )
                OutlinedButton(onClick = {
                    scope.launch {
                        vm.actions.clearCache()
                        cacheBytes = vm.actions.cacheSize()
                    }
                }) { Text(stringResource(R.string.clear_cache)) }
            }
            OutlinedButton(onClick = onOpenDownloads, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Download, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.downloads))
            }
        }
        SettingsCard(stringResource(R.string.about)) {
            Text(stringResource(R.string.about_text))
            Text(
                stringResource(R.string.version, info.versionName.orEmpty(), PackageInfoCompat.getLongVersionCode(info).toInt()),
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
            )
            TextButton(onClick = { showPrivacy = true }) { Text(stringResource(R.string.privacy)) }
        }
        SettingsCard(stringResource(R.string.support)) {
            Text(BuildConfig.SUPPORT_EMAIL)
            OutlinedButton(onClick = {
                val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${BuildConfig.SUPPORT_EMAIL}"))
                    .putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
                noMailApp = runCatching { context.startActivity(mail) }.isFailure
            }) { Text(stringResource(R.string.support)) }
            if (noMailApp) Text(stringResource(R.string.no_app_found), color = MaterialTheme.colorScheme.error)
        }
    }

    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            title = { Text(stringResource(R.string.privacy)) },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) { Text(stringResource(R.string.privacy_text)) } },
            confirmButton = { TextButton(onClick = { showPrivacy = false }) { Text(stringResource(R.string.close)) } },
        )
    }
}

@Composable
fun DownloadsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val catalog by vm.catalog.collectAsStateWithLifecycle()
    val user by vm.user.collectAsStateWithLifecycle()
    val language = currentLanguage()
    LaunchedEffect(Unit) { vm.forgetMissingDownloads() }
    val items = remember(catalog, user.downloads) {
        user.downloads.keys.mapNotNull { catalog?.wallpaper(it) }.sortedBy { it.id }
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) }
            Text(stringResource(R.string.downloads), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        if (items.isEmpty()) {
            EmptyState(Icons.Filled.Download, stringResource(R.string.downloads_empty), stringResource(R.string.downloads_hint))
        } else {
            LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items, key = { it.id }) { w ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ThumbImage(w.thumbUri, null, Modifier.size(width = 54.dp, height = 96.dp).clip(RoundedCornerShape(10.dp)))
                        Text(w.title(language), Modifier.weight(1f).padding(horizontal = 12.dp), maxLines = 1)
                        IconButton(onClick = { vm.deleteDownload(w.id) }) {
                            Icon(Icons.Filled.Delete, stringResource(R.string.delete_download), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
