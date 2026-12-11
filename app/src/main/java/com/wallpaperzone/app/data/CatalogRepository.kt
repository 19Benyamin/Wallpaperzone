package com.wallpaperzone.app.data

import android.content.Context
import com.wallpaperzone.app.domain.Catalog
import com.wallpaperzone.app.domain.Category
import com.wallpaperzone.app.domain.Wallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Reads assets/catalog.json. To add content, drop the image into assets/wallpapers and
 * assets/thumbs and add an entry to the JSON. No code change is needed.
 */
class CatalogRepository(private val context: Context) {

    suspend fun load(): Catalog = withContext(Dispatchers.IO) {
        val root = JSONObject(context.assets.open("catalog.json").bufferedReader().use { it.readText() })
        Catalog(
            categories = root.getJSONArray("categories").objects().map {
                Category(it.getString("id"), it.getString("nameFa"), it.getString("nameEn"), it.getString("cover"))
            },
            wallpapers = root.getJSONArray("wallpapers").objects().map {
                val tags = it.getJSONArray("tags")
                Wallpaper(
                    id = it.getString("id"),
                    categoryId = it.getString("category"),
                    titleFa = it.getString("titleFa"),
                    titleEn = it.getString("titleEn"),
                    tags = List(tags.length()) { i -> tags.getString(i) },
                    addedAt = it.getString("addedAt"),
                    popularity = it.getInt("popularity"),
                    featured = it.getBoolean("featured"),
                    amoled = it.getBoolean("amoled"),
                )
            },
        )
    }

    private fun JSONArray.objects(): List<JSONObject> = List(length()) { getJSONObject(it) }
}
