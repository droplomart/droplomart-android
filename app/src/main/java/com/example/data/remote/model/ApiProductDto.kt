package com.example.data.remote.model

import com.example.data.model.Product
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.net.URLEncoder

@JsonClass(generateAdapter = true)
data class ApiProductDto(
    @param:Json(name = "id") val id: Long? = null,
    @param:Json(name = "name") val name: String? = null,
    @param:Json(name = "title") val title: String? = null,
    @param:Json(name = "slug") val slug: String? = null,
    @param:Json(name = "title_bn") val titleBn: String? = null,
    @param:Json(name = "short_description") val shortDescription: String? = null,
    @param:Json(name = "description") val description: String? = null,
    @param:Json(name = "category") val category: String? = null,
    @param:Json(name = "cat_id") val catId: String? = null,
    @param:Json(name = "sub_category") val subCategory: String? = null,
    @param:Json(name = "brand") val brand: String? = null,
    @param:Json(name = "regular_price") val regularPrice: String? = null,
    @param:Json(name = "base_price") val basePrice: String? = null,
    @param:Json(name = "discount_price") val discountPrice: String? = null,
    @param:Json(name = "sale_price") val salePrice: String? = null,
    @param:Json(name = "price") val price: String? = null,
    @param:Json(name = "rating") val rating: Float? = null,
    @param:Json(name = "review_count") val reviewCount: Int? = null,
    @param:Json(name = "qty") val qty: String? = null,
    @param:Json(name = "stock") val stock: String? = null,
    @param:Json(name = "is_featured") val isFeatured: Boolean? = null,
    @param:Json(name = "is_best_seller") val isBestSeller: Boolean? = null,
    @param:Json(name = "is_flash_deal") val isFlashDeal: Boolean? = null,
    @param:Json(name = "flash_deal_end_time") val flashDealEndTime: Long? = null,
    @param:Json(name = "image") val image: String? = null,
    @param:Json(name = "images") val images: List<String>? = null,
    @param:Json(name = "image_urls") val imageUrls: List<String>? = null,
    @param:Json(name = "image_url") val singleImageUrl: String? = null,
    @param:Json(name = "available_sizes") val availableSizes: List<String>? = null,
    @param:Json(name = "available_colors") val availableColors: List<String>? = null,
    @param:Json(name = "warranty") val warranty: String? = null,
    @param:Json(name = "sku") val sku: String? = null
) {
    fun toDomainProduct(): Product {
        val resolvedTitle = (name ?: title ?: "Droplomart Product").trim()

        val parsedBasePrice = (regularPrice ?: basePrice ?: price ?: "0").toDoubleOrNull() ?: 0.0
        val parsedDiscountPrice = (discountPrice ?: salePrice ?: regularPrice ?: "0").toDoubleOrNull() ?: parsedBasePrice

        val parsedStock = (qty ?: stock ?: "20").toIntOrNull() ?: 20

        val categoryResolved = when {
            !category.isNullOrBlank() -> category
            catId == "1" -> "Electronic"
            catId == "2" -> "Health & Beauty"
            catId == "3" -> "Kitchen Tools"
            catId == "4" -> "LifeStyle"
            catId == "5" -> "Smart Gadgets"
            catId == "10" -> "Kids"
            else -> "Smart Gadgets"
        }

        val resolvedImages = mutableListOf<String>()
        val candidateImages = mutableListOf<String>()

        if (!image.isNullOrBlank()) candidateImages.add(image)
        if (!singleImageUrl.isNullOrBlank()) candidateImages.add(singleImageUrl)
        images?.let { candidateImages.addAll(it.filter { img -> img.isNotBlank() }) }
        imageUrls?.let { candidateImages.addAll(it.filter { img -> img.isNotBlank() }) }

        for (img in candidateImages) {
            val trimmedImg = img.trim()
            if (trimmedImg.startsWith("http://") || trimmedImg.startsWith("https://")) {
                if (!resolvedImages.contains(trimmedImg)) {
                    resolvedImages.add(trimmedImg)
                }
            } else {
                val cleanFileName = trimmedImg.removePrefix("/").removePrefix("category/").removePrefix("product/images/")
                try {
                    val encoded = URLEncoder.encode(cleanFileName, "UTF-8").replace("+", "%20")
                    val productImgUrl = "https://droplomart.com.bd/product/images/$encoded"
                    val categoryImgUrl = "https://droplomart.com.bd/category/$encoded"
                    if (!resolvedImages.contains(productImgUrl)) resolvedImages.add(productImgUrl)
                    if (!resolvedImages.contains(categoryImgUrl)) resolvedImages.add(categoryImgUrl)
                } catch (e: Exception) {
                    val fallback = cleanFileName.replace(" ", "%20")
                    val productImgUrl = "https://droplomart.com.bd/product/images/$fallback"
                    val categoryImgUrl = "https://droplomart.com.bd/category/$fallback"
                    if (!resolvedImages.contains(productImgUrl)) resolvedImages.add(productImgUrl)
                    if (!resolvedImages.contains(categoryImgUrl)) resolvedImages.add(categoryImgUrl)
                }
            }
        }

        if (resolvedImages.isEmpty()) {
            resolvedImages.add("https://picsum.photos/seed/${id ?: 200}/600/600")
        }

        val productDescription = when {
            !description.isNullOrBlank() -> description
            !shortDescription.isNullOrBlank() -> shortDescription
            else -> "100% Authentic $resolvedTitle from Droplomart. Fast delivery across Bangladesh with cash on delivery."
        }

        return Product(
            id = id ?: System.currentTimeMillis() % 100000,
            title = resolvedTitle,
            titleBn = titleBn ?: "",
            description = productDescription,
            category = categoryResolved,
            subCategory = subCategory ?: "",
            brand = brand ?: "Droplomart",
            basePrice = if (parsedBasePrice > 0) parsedBasePrice else parsedDiscountPrice,
            discountPrice = parsedDiscountPrice,
            rating = rating ?: 4.8f,
            reviewCount = reviewCount ?: (15 + ((id ?: 10) % 30).toInt()),
            stockCount = parsedStock,
            isFeatured = isFeatured ?: (id != null && id % 2L == 0L),
            isBestSeller = isBestSeller ?: (id != null && id % 3L == 0L),
            isFlashDeal = isFlashDeal ?: (id != null && id % 4L == 0L && parsedDiscountPrice < parsedBasePrice),
            flashDealEndTime = flashDealEndTime ?: (System.currentTimeMillis() + 86400000L * 2),
            imageUrls = resolvedImages,
            availableSizes = availableSizes ?: emptyList(),
            availableColors = availableColors ?: emptyList(),
            warranty = warranty ?: "7 Days Replacement Warranty",
            sku = sku ?: (slug ?: "DM-${id ?: 100}")
        )
    }
}

@JsonClass(generateAdapter = true)
data class ApiProductsResponse(
    @param:Json(name = "status") val status: String? = null,
    @param:Json(name = "message") val message: String? = null,
    @param:Json(name = "data") val data: List<ApiProductDto>? = null,
    @param:Json(name = "products") val products: List<ApiProductDto>? = null,
    @param:Json(name = "results") val results: List<ApiProductDto>? = null,
    @param:Json(name = "current_page") val currentPage: Int? = null,
    @param:Json(name = "last_page") val lastPage: Int? = null
)
