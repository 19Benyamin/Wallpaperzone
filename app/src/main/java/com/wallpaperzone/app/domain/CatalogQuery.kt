package com.wallpaperzone.app.domain

enum class SortOrder { NEWEST, POPULAR }

data class CatalogQuery(
    val text: String = "",
    val categoryId: String? = null,
    val amoledOnly: Boolean = false,
    val sort: SortOrder = SortOrder.NEWEST,
)

/** Makes Persian and English text comparable (Arabic letter forms, digits, half-spaces). */
fun normalize(input: String): String = buildString {
    for (ch in input.trim().lowercase()) {
        when (ch) {
            'ي', 'ى' -> append('ی')
            'ك' -> append('ک')
            'ة', 'ۀ' -> append('ه')
            'أ', 'إ', 'آ' -> append('ا')
            '\u200c', '\u0654' -> Unit
            in '۰'..'۹' -> append('0' + (ch - '۰'))
            in '٠'..'٩' -> append('0' + (ch - '٠'))
            else -> append(ch)
        }
    }
}

/** Views and applies on this device raise a wallpaper above its shipped score. */
fun score(wallpaper: Wallpaper, usage: Map<String, Int>): Int =
    wallpaper.popularity + (usage[wallpaper.id] ?: 0) * 3

fun Catalog.query(query: CatalogQuery, usage: Map<String, Int> = emptyMap()): List<Wallpaper> {
    val words = normalize(query.text).split(' ').filter { it.isNotEmpty() }
    val byId = categories.associateBy { it.id }
    val matches = wallpapers.filter { w ->
        if (query.categoryId != null && w.categoryId != query.categoryId) return@filter false
        if (query.amoledOnly && !w.amoled) return@filter false
        if (words.isEmpty()) return@filter true
        val category = byId[w.categoryId]
        val haystack = normalize(
            listOf(w.titleFa, w.titleEn, category?.nameFa.orEmpty(), category?.nameEn.orEmpty())
                .plus(w.tags)
                .joinToString(" "),
        )
        words.all { it in haystack }
    }
    return when (query.sort) {
        SortOrder.NEWEST -> matches.sortedByDescending { it.addedAt }
        SortOrder.POPULAR -> matches.sortedByDescending { score(it, usage) }
    }
}
