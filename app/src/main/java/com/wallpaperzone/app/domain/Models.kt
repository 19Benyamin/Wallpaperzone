package com.wallpaperzone.app.domain

data class Category(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val cover: String,
) {
    fun name(language: String) = if (language == "fa") nameFa else nameEn
}

data class Wallpaper(
    val id: String,
    val categoryId: String,
    val titleFa: String,
    val titleEn: String,
    val tags: List<String>,
    /** ISO date (yyyy-MM-dd), so plain string order is date order. */
    val addedAt: String,
    /** Editorial score shipped in the catalog; there is no server-side statistic. */
    val popularity: Int,
    val featured: Boolean,
    val amoled: Boolean,
) {
    fun title(language: String) = if (language == "fa") titleFa else titleEn
    val assetPath: String get() = "wallpapers/$id.webp"
    val imageUri: String get() = "file:///android_asset/$assetPath"
    val thumbUri: String get() = "file:///android_asset/thumbs/$id.webp"
}

data class Catalog(val categories: List<Category>, val wallpapers: List<Wallpaper>) {
    fun wallpaper(id: String) = wallpapers.firstOrNull { it.id == id }
    fun category(id: String) = categories.firstOrNull { it.id == id }
}
