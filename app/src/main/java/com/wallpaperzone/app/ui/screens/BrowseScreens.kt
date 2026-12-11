package com.wallpaperzone.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wallpaperzone.app.AppViewModel
import com.wallpaperzone.app.R
import com.wallpaperzone.app.domain.Catalog
import com.wallpaperzone.app.domain.CatalogQuery
import com.wallpaperzone.app.domain.SortOrder
import com.wallpaperzone.app.domain.Wallpaper
import com.wallpaperzone.app.domain.query
import com.wallpaperzone.app.domain.score
import com.wallpaperzone.app.ui.EmptyState
import com.wallpaperzone.app.ui.LoadingOrError
import com.wallpaperzone.app.ui.SectionTitle
import com.wallpaperzone.app.ui.ThumbImage
import com.wallpaperzone.app.ui.WallpaperCard
import com.wallpaperzone.app.ui.currentLanguage
import com.wallpaperzone.app.ui.neonBorder
import com.wallpaperzone.app.ui.neonBrush
import com.wallpaperzone.app.ui.theme.Neon

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onOpenWallpaper: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onSearch: () -> Unit,
) {
    val catalog by vm.catalog.collectAsStateWithLifecycle()
    val failed by vm.loadFailed.collectAsStateWithLifecycle()
    val user by vm.user.collectAsStateWithLifecycle()
    val data = catalog
    if (data == null) {
        LoadingOrError(failed, vm::load)
        return
    }
    val language = currentLanguage()
    val featured = remember(data) { data.wallpapers.filter { it.featured } }
    val trending = remember(data, user.usage) { data.query(CatalogQuery(sort = SortOrder.POPULAR), user.usage).take(10) }
    val recent = remember(data) { data.query(CatalogQuery(sort = SortOrder.NEWEST)).take(10) }
    val favorites = remember(data, user.favorites) { data.wallpapers.filter { it.id in user.favorites } }
    val popularCategories = remember(data, user.usage) {
        data.categories.sortedByDescending { c ->
            data.wallpapers.filter { it.categoryId == c.id }.sumOf { score(it, user.usage) }
        }.take(8)
    }

    @Composable
    fun row(list: List<Wallpaper>) {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list, key = { it.id }) { w ->
                WallpaperCard(
                    w, w.id in user.favorites, { onOpenWallpaper(w.id) }, { vm.toggleFavorite(w.id) },
                    Modifier.width(140.dp),
                )
            }
        }
    }

    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(Modifier.padding(horizontal = 16.dp).padding(top = 12.dp)) {
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium.copy(brush = neonBrush),
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    stringResource(R.string.brand_tagline),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(26.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .neonBorder(RoundedCornerShape(26.dp))
                        .clickable(onClick = onSearch).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Search, null, tint = Neon.Purple)
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.search_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item { SectionTitle(stringResource(R.string.featured), Modifier.padding(top = 12.dp)) }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(featured, key = { it.id }) { w ->
                    WallpaperCard(
                        w, w.id in user.favorites, { onOpenWallpaper(w.id) }, { vm.toggleFavorite(w.id) },
                        Modifier.width(200.dp),
                    )
                }
            }
        }
        item { SectionTitle(stringResource(R.string.popular_categories), Modifier.padding(top = 12.dp)) }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(popularCategories, key = { it.id }) { c ->
                    Column(Modifier.width(92.dp).clickable { onOpenCategory(c.id) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        ThumbImage(
                            "file:///android_asset/thumbs/${c.cover}.webp", c.name(language),
                            Modifier.size(84.dp).clip(RoundedCornerShape(42.dp)).neonBorder(RoundedCornerShape(42.dp)),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(c.name(language), maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        item { SectionTitle(stringResource(R.string.trending), Modifier.padding(top = 12.dp)) }
        item { row(trending) }
        item { SectionTitle(stringResource(R.string.recent), Modifier.padding(top = 12.dp)) }
        item { row(recent) }
        item { SectionTitle(stringResource(R.string.your_favorites), Modifier.padding(top = 12.dp)) }
        item {
            if (favorites.isEmpty()) {
                Text(
                    stringResource(R.string.favorites_hint), Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                row(favorites)
            }
        }
    }
}

/** Used for both search (categoryId == null) and one category's collection. */
@Composable
fun BrowseScreen(
    vm: AppViewModel,
    categoryId: String?,
    onBack: () -> Unit,
    onOpenWallpaper: (String) -> Unit,
) {
    val catalog by vm.catalog.collectAsStateWithLifecycle()
    val user by vm.user.collectAsStateWithLifecycle()
    val language = currentLanguage()
    var text by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(SortOrder.NEWEST) }
    var amoled by rememberSaveable { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val data: Catalog? = catalog
    val category = data?.category(categoryId.orEmpty())

    androidx.compose.runtime.LaunchedEffect(categoryId) {
        if (categoryId == null) runCatching { focus.requestFocus() }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
            }
            if (categoryId == null) {
                OutlinedTextField(
                    value = text, onValueChange = { text = it },
                    modifier = Modifier.weight(1f).focusRequester(focus).padding(end = 12.dp),
                    singleLine = true, shape = RoundedCornerShape(26.dp),
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (text.isNotEmpty()) IconButton(onClick = { text = "" }) {
                            Icon(Icons.Filled.Close, stringResource(R.string.clear))
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                )
            } else {
                Text(
                    category?.name(language).orEmpty(), Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                )
            }
        }
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(sort == SortOrder.NEWEST, { sort = SortOrder.NEWEST }, { Text(stringResource(R.string.sort_newest)) })
            FilterChip(sort == SortOrder.POPULAR, { sort = SortOrder.POPULAR }, { Text(stringResource(R.string.sort_popular)) })
            FilterChip(amoled, { amoled = !amoled }, { Text(stringResource(R.string.filter_amoled)) })
        }
        if (data == null) {
            Box(Modifier.fillMaxSize())
            return@Column
        }
        val results = remember(data, text, categoryId, amoled, sort, user.usage) {
            data.query(CatalogQuery(text, categoryId, amoled, sort), user.usage)
        }
        if (results.isEmpty()) {
            EmptyState(
                Icons.Filled.SearchOff,
                stringResource(if (categoryId == null) R.string.no_results else R.string.cat_empty),
                stringResource(R.string.no_results_hint),
            )
        } else {
            WallpaperGrid(results, user.favorites, vm::toggleFavorite, onOpenWallpaper)
        }
    }
}

@Composable
fun WallpaperGrid(
    list: List<Wallpaper>,
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onOpen: (String) -> Unit,
    header: (@Composable () -> Unit)? = null,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (header != null) item(span = { GridItemSpan(maxLineSpan) }) { header() }
        items(list, key = { it.id }) { w ->
            WallpaperCard(w, w.id in favorites, { onOpen(w.id) }, { onToggleFavorite(w.id) })
        }
    }
}

@Composable
fun CategoriesScreen(vm: AppViewModel, onOpenCategory: (String) -> Unit) {
    val catalog by vm.catalog.collectAsStateWithLifecycle()
    val failed by vm.loadFailed.collectAsStateWithLifecycle()
    val data = catalog
    if (data == null) {
        LoadingOrError(failed, vm::load)
        return
    }
    val language = currentLanguage()
    Column(Modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.tab_categories), Modifier.padding(16.dp),
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(data.categories, key = { it.id }) { c ->
                val count = data.wallpapers.count { it.categoryId == c.id }
                val shape = RoundedCornerShape(20.dp)
                Box(
                    Modifier.fillMaxWidth().aspectRatio(1.1f).clip(shape).neonBorder(shape)
                        .clickable { onOpenCategory(c.id) },
                ) {
                    ThumbImage("file:///android_asset/thumbs/${c.cover}.webp", null, Modifier.fillMaxSize())
                    Column(
                        Modifier.align(Alignment.BottomStart).fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD000000))))
                            .padding(12.dp).padding(top = 14.dp),
                    ) {
                        Text(c.name(language), color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(
                            stringResource(R.string.count_wallpapers, count), color = Color(0xFFD8B4FE),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(vm: AppViewModel, onOpenWallpaper: (String) -> Unit, onOpenDownloads: () -> Unit) {
    val catalog by vm.catalog.collectAsStateWithLifecycle()
    val user by vm.user.collectAsStateWithLifecycle()
    val data = catalog
    val favorites = remember(data, user.favorites) { data?.wallpapers?.filter { it.id in user.favorites }.orEmpty() }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.tab_favorites), Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
            )
            IconButton(onClick = onOpenDownloads) {
                Icon(Icons.Filled.Download, stringResource(R.string.downloads), tint = Neon.Purple)
            }
        }
        if (favorites.isEmpty()) {
            EmptyState(Icons.Filled.Favorite, stringResource(R.string.favorites_empty), stringResource(R.string.favorites_hint))
        } else {
            WallpaperGrid(favorites, user.favorites, vm::toggleFavorite, onOpenWallpaper)
        }
    }
}
