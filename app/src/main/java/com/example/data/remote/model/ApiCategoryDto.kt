package com.example.data.remote.model

import com.example.data.model.CategoryItem
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.net.URLEncoder

@JsonClass(generateAdapter = true)
data class ApiCategoryDto(
    @param:Json(name = "id") val id: Any? = null,
    @param:Json(name = "name") val name: String? = null,
    @param:Json(name = "category_name") val categoryName: String? = null,
    @param:Json(name = "cat_name") val catName: String? = null,
    @param:Json(name = "title") val title: String? = null,
    @param:Json(name = "title_bn") val titleBn: String? = null,
    @param:Json(name = "name_bn") val nameBn: String? = null,
    @param:Json(name = "slug") val slug: String? = null,
    @param:Json(name = "image") val image: String? = null,
    @param:Json(name = "icon") val icon: String? = null,
    @param:Json(name = "icon_path") val iconPath: String? = null,
    @param:Json(name = "image_path") val imagePath: String? = null,
    @param:Json(name = "image_url") val imageUrl: String? = null,
    @param:Json(name = "product_count") val productCount: Any? = null,
    @param:Json(name = "products_count") val productsCount: Any? = null,
    @param:Json(name = "productCount") val camelProductCount: Any? = null,
    @param:Json(name = "productsCount") val camelProductsCount: Any? = null,
    @param:Json(name = "item_count") val itemCount: Any? = null,
    @param:Json(name = "items_count") val itemsCount: Any? = null,
    @param:Json(name = "total_products") val totalProducts: Any? = null,
    @param:Json(name = "total_items") val totalItems: Any? = null,
    @param:Json(name = "count") val countValue: Any? = null,
    @param:Json(name = "status") val status: Any? = null
) {
    fun toDomainCategory(): CategoryItem {
        val resolvedId = (id?.toString() ?: slug ?: "cat_${System.currentTimeMillis()}").trim()
        val resolvedName = (name ?: categoryName ?: catName ?: title ?: "Category").trim()
        val resolvedNameBn = (nameBn ?: titleBn ?: resolvedName).trim()
        val count = listOf(productCount, productsCount, camelProductCount, camelProductsCount, itemCount, itemsCount, totalProducts, totalItems, countValue)
            .firstNotNullOfOrNull { raw ->
                when (raw) {
                    is Number -> raw.toInt()
                    is String -> raw.trim().toIntOrNull()
                    else -> null
                }
            } ?: 0

        val candidateImg = (imageUrl ?: image ?: iconPath ?: imagePath ?: icon ?: "").trim()
        val formattedImageUrl = when {
            candidateImg.isBlank() -> ""
            candidateImg.startsWith("http://") || candidateImg.startsWith("https://") -> candidateImg
            else -> {
                val cleanPath = candidateImg.removePrefix("/").removePrefix("category/")
                try {
                    val encoded = URLEncoder.encode(cleanPath, "UTF-8").replace("+", "%20")
                    "https://droplomart.com.bd/category/$encoded"
                } catch (e: Exception) {
                    val fallback = cleanPath.replace(" ", "%20")
                    "https://droplomart.com.bd/category/$fallback"
                }
            }
        }

        val bannerColor: Long = when {
            resolvedName.contains("Beauty", ignoreCase = true) -> 0xFFE91E63
            resolvedName.contains("Kitchen", ignoreCase = true) -> 0xFF006C4C
            resolvedName.contains("Gaming", ignoreCase = true) -> 0xFF0284C7
            resolvedName.contains("Watch", ignoreCase = true) -> 0xFF7C3AED
            resolvedName.contains("Gadget", ignoreCase = true) -> 0xFF006C4C
            resolvedName.contains("Electronic", ignoreCase = true) -> 0xFFD97706
            else -> 0xFF006C4C
        }

        val icon = when {
            resolvedName.contains("Beauty", ignoreCase = true) -> "spa"
            resolvedName.contains("Kitchen", ignoreCase = true) -> "kitchen"
            resolvedName.contains("Gaming", ignoreCase = true) -> "videogame_asset"
            resolvedName.contains("Watch", ignoreCase = true) -> "watch"
            resolvedName.contains("Electronic", ignoreCase = true) -> "bolt"
            else -> "category"
        }

        return CategoryItem(
            id = resolvedId,
            name = resolvedName,
            nameBn = resolvedNameBn,
            iconName = icon,
            itemCount = count,
            bannerColorHex = bannerColor,
            imageUrl = formattedImageUrl
        )
    }
}

@JsonClass(generateAdapter = true)
data class ApiCategoriesResponse(
    @param:Json(name = "status") val status: String? = null,
    @param:Json(name = "message") val message: String? = null,
    @param:Json(name = "data") val data: List<ApiCategoryDto>? = null,
    @param:Json(name = "categories") val categories: List<ApiCategoryDto>? = null
)
