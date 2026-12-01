package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val titleBn: String = "",
    val description: String,
    val category: String,
    val subCategory: String = "",
    val brand: String,
    val basePrice: Double,
    val discountPrice: Double,
    val rating: Float = 4.8f,
    val reviewCount: Int = 24,
    val stockCount: Int = 15,
    val isFeatured: Boolean = false,
    val isBestSeller: Boolean = false,
    val isFlashDeal: Boolean = false,
    val flashDealEndTime: Long = 0L,
    val imageUrls: List<String> = emptyList(),
    val availableSizes: List<String> = emptyList(),
    val availableColors: List<String> = emptyList(),
    val specifications: Map<String, String> = emptyMap(),
    val warranty: String = "7 Days Replacement & Official Warranty",
    val sku: String = ""
) {
    val discountPercentage: Int
        get() = if (basePrice > discountPrice && basePrice > 0) {
            (((basePrice - discountPrice) / basePrice) * 100).toInt()
        } else 0
}

@Entity(tableName = "product_reviews")
data class ProductReview(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long,
    val userName: String,
    val rating: Float,
    val comment: String,
    val date: String,
    val isVerifiedPurchase: Boolean = true
)

@Entity(tableName = "product_qa")
data class ProductQA(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long,
    val question: String,
    val answer: String? = null,
    val askedBy: String,
    val answeredBy: String? = null,
    val date: String
)

data class CategoryItem(
    val id: String,
    val name: String,
    val nameBn: String,
    val iconName: String,
    val itemCount: Int = 0,
    val bannerColorHex: Long = 0xFF006C4C,
    val imageUrl: String = ""
)

data class HeroBannerItem(
    val id: String = "1",
    val title: String,
    val subtitle: String,
    val tag: String,
    val startColorHex: Long = 0xFF006C4C,
    val endColorHex: Long = 0xFF004D34,
    val imageUrl: String,
    val actionUrl: String = ""
)

data class BrandItem(
    val id: String,
    val name: String,
    val logoText: String,
    val category: String,
    val origin: String = "Official Store"
)
