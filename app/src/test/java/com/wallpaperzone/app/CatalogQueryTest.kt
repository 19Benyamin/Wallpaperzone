package com.wallpaperzone.app

import com.wallpaperzone.app.domain.Catalog
import com.wallpaperzone.app.domain.CatalogQuery
import com.wallpaperzone.app.domain.Category
import com.wallpaperzone.app.domain.SortOrder
import com.wallpaperzone.app.domain.Wallpaper
import com.wallpaperzone.app.domain.normalize
import com.wallpaperzone.app.domain.query
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogQueryTest {
    private val catalog = Catalog(
        categories = listOf(Category("cars", "خودرو", "Cars", "cars_1"), Category("amoled", "امولد", "AMOLED", "amoled_1")),
        wallpapers = listOf(
            Wallpaper("a", "cars", "شتاب بنفش", "Purple Rush", listOf("ماشین", "speed"), "2026-09-01", 50, false, false),
            Wallpaper("b", "cars", "شتاب سرخ", "Red Rush", listOf("ماشين"), "2026-11-01", 90, false, true),
            Wallpaper("c", "amoled", "حلقه‌ها", "Rings", listOf("black"), "2026-10-01", 70, false, true),
        ),
    )

    private fun ids(q: CatalogQuery, usage: Map<String, Int> = emptyMap()) = catalog.query(q, usage).map { it.id }

    @Test fun newestFirst() = assertEquals(listOf("b", "c", "a"), ids(CatalogQuery()))
    @Test fun popularFirst() = assertEquals(listOf("b", "c", "a"), ids(CatalogQuery(sort = SortOrder.POPULAR)))
    @Test fun usageRaisesRank() = assertEquals("a", ids(CatalogQuery(sort = SortOrder.POPULAR), mapOf("a" to 30)).first())
    @Test fun searchByEnglishTitle() = assertEquals(listOf("b"), ids(CatalogQuery(text = "red")))
    @Test fun searchByCategoryName() = assertEquals(listOf("b", "a"), ids(CatalogQuery(text = "خودرو")))
    @Test fun arabicYaMatchesPersianYa() = assertEquals(listOf("b", "a"), ids(CatalogQuery(text = "ماشين")))
    @Test fun halfSpaceIgnored() = assertEquals(listOf("c"), ids(CatalogQuery(text = "حلقهها")))
    @Test fun allWordsMustMatch() = assertEquals(listOf("a"), ids(CatalogQuery(text = "rush speed")))
    @Test fun amoledFilter() = assertEquals(listOf("b", "c"), ids(CatalogQuery(amoledOnly = true)))
    @Test fun categoryFilter() = assertEquals(listOf("c"), ids(CatalogQuery(categoryId = "amoled")))
    @Test fun digitsNormalized() = assertEquals("7", normalize("۷"))
}
