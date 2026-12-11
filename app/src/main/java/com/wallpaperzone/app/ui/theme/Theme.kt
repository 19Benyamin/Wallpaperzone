package com.wallpaperzone.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.wallpaperzone.app.data.ThemeMode

object Neon {
    val Purple = Color(0xFFA855F7)
    val Pink = Color(0xFFE879F9)
    val Deep = Color(0xFF7C3AED)
    val Night = Color(0xFF07040D)
    val Panel = Color(0xFF130C22)
}

private val NeonScheme = darkColorScheme(
    primary = Neon.Purple, onPrimary = Color.Black,
    secondary = Neon.Pink, onSecondary = Color.Black,
    background = Neon.Night, onBackground = Color(0xFFEDE6FA),
    surface = Neon.Night, onSurface = Color(0xFFEDE6FA),
    surfaceVariant = Neon.Panel, onSurfaceVariant = Color(0xFFC9BCE3),
    surfaceContainerLow = Neon.Panel, surfaceContainer = Neon.Panel,
    surfaceContainerHigh = Color(0xFF1C1230), surfaceContainerHighest = Color(0xFF241839),
    outline = Color(0xFF5B4584), error = Color(0xFFFF6B8B),
)

private val AmoledScheme = NeonScheme.copy(
    background = Color.Black, surface = Color.Black, surfaceVariant = Color(0xFF0D0D0D),
    surfaceContainerLow = Color(0xFF0A0A0A), surfaceContainer = Color(0xFF0D0D0D),
    surfaceContainerHigh = Color(0xFF141414), surfaceContainerHighest = Color(0xFF1B1B1B),
)

private val LightScheme = lightColorScheme(
    primary = Neon.Deep, onPrimary = Color.White,
    secondary = Color(0xFFA21CAF),
    background = Color(0xFFF8F5FF), surface = Color(0xFFF8F5FF),
    surfaceVariant = Color(0xFFEDE4FF), onSurface = Color(0xFF1B1030),
)

@Composable
fun WallpaperZoneTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val scheme = when (mode) {
        ThemeMode.NEON -> NeonScheme
        ThemeMode.AMOLED -> AmoledScheme
        ThemeMode.LIGHT -> LightScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = mode == ThemeMode.LIGHT
            controller.isAppearanceLightNavigationBars = mode == ThemeMode.LIGHT
        }
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
