package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long,
    val productTitle: String,
    val brand: String,
    val imageUrl: String,
    val selectedSize: String = "",
    val selectedColor: String = "",
    val price: Double,
    val originalPrice: Double,
    val quantity: Int = 1,
    val isSelected: Boolean = true
)

@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey
    val productId: Long,
    val productTitle: String,
    val brand: String,
    val imageUrl: String,
    val price: Double,
    val originalPrice: Double,
    val rating: Float = 4.5f,
    val stockStatus: String = "In Stock",
    val addedTimestamp: Long = System.currentTimeMillis()
)
