package com.wallpaperzone.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wallpaperzone.app.ui.screens.BrowseScreen
import com.wallpaperzone.app.ui.screens.CategoriesScreen
import com.wallpaperzone.app.ui.screens.DownloadsScreen
import com.wallpaperzone.app.ui.screens.FavoritesScreen
import com.wallpaperzone.app.ui.screens.HomeScreen
import com.wallpaperzone.app.ui.screens.LiveDetailScreen
import com.wallpaperzone.app.ui.screens.LiveListScreen
import com.wallpaperzone.app.ui.screens.SettingsScreen
import com.wallpaperzone.app.ui.screens.ViewerScreen
import com.wallpaperzone.app.ui.theme.WallpaperZoneTheme

private object Route {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val LIVE = "live"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val SEARCH = "search"
    const val DOWNLOADS = "downloads"
    const val CATEGORY = "category/{id}"
    const val VIEWER = "viewer/{id}"
    const val LIVE_ITEM = "live/{id}"
}

private class Tab(val route: String, val label: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val tabs = listOf(
    Tab(Route.HOME, R.string.tab_home, Icons.Filled.Home),
    Tab(Route.CATEGORIES, R.string.tab_categories, Icons.Filled.Category),
    Tab(Route.LIVE, R.string.tab_live, Icons.Filled.PlayCircle),
    Tab(Route.FAVORITES, R.string.tab_favorites, Icons.Filled.Favorite),
    Tab(Route.SETTINGS, R.string.tab_settings, Icons.Filled.Settings),
)

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Persian is the default. Checked after super.onCreate, when a saved choice has been restored.
        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fa"))
        }
        enableEdgeToEdge()
        setContent {
            val vm: AppViewModel = viewModel()
            val user by vm.user.collectAsStateWithLifecycle()
            WallpaperZoneTheme(user.theme) { AppRoot(vm) }
        }
    }
}

@androidx.compose.runtime.Composable
private fun AppRoot(vm: AppViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = entry?.destination?.route
    val fullScreen = current == Route.VIEWER || current == Route.LIVE_ITEM

    fun openTab(route: String) = nav.navigate(route) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    val openWallpaper = { id: String -> nav.navigate("viewer/$id") }
    val openCategory = { id: String -> nav.navigate("category/$id") }
    val back: () -> Unit = { nav.popBackStack() }

    Scaffold(
        bottomBar = {
            if (!fullScreen) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current == tab.route,
                            onClick = { openTab(tab.route) },
                            icon = { Icon(tab.icon, null) },
                            label = { Text(stringResource(tab.label), maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(),
                        )
                    }
                }
            }
        },
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = Route.HOME,
            modifier = Modifier.padding(if (fullScreen) PaddingValues(0.dp) else inner),
            enterTransition = { fadeIn(tween(220)) + scaleIn(tween(220), initialScale = .97f) },
            exitTransition = { fadeOut(tween(120)) },
            popEnterTransition = { fadeIn(tween(220)) + scaleIn(tween(220), initialScale = .97f) },
            popExitTransition = { fadeOut(tween(120)) },
        ) {
            composable(Route.HOME) { HomeScreen(vm, openWallpaper, openCategory) { nav.navigate(Route.SEARCH) } }
            composable(Route.CATEGORIES) { CategoriesScreen(vm, openCategory) }
            composable(Route.LIVE) { LiveListScreen { nav.navigate("live/$it") } }
            composable(Route.FAVORITES) { FavoritesScreen(vm, openWallpaper) { nav.navigate(Route.DOWNLOADS) } }
            composable(Route.SETTINGS) { SettingsScreen(vm) { nav.navigate(Route.DOWNLOADS) } }
            composable(Route.SEARCH) { BrowseScreen(vm, null, back, openWallpaper) }
            composable(Route.DOWNLOADS) { DownloadsScreen(vm, back) }
            composable(Route.CATEGORY, listOf(navArgument("id") { type = NavType.StringType })) {
                BrowseScreen(vm, it.arguments?.getString("id"), back, openWallpaper)
            }
            composable(Route.VIEWER, listOf(navArgument("id") { type = NavType.StringType })) {
                ViewerScreen(vm, it.arguments?.getString("id").orEmpty(), back)
            }
            composable(Route.LIVE_ITEM, listOf(navArgument("id") { type = NavType.StringType })) {
                LiveDetailScreen(it.arguments?.getString("id").orEmpty(), back)
            }
        }
    }
}
