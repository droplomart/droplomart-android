package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Product
import com.example.data.model.ProductQA
import com.example.data.model.ProductReview
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id DESC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    fun getProductById(id: Long): Flow<Product?>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductByIdDirect(id: Long): Product?

    @Query("SELECT * FROM products WHERE category = :category ORDER BY id DESC")
    fun getProductsByCategory(category: String): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE isFeatured = 1 ORDER BY id DESC")
    fun getFeaturedProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE isBestSeller = 1 ORDER BY id DESC")
    fun getBestSellerProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE isFlashDeal = 1 ORDER BY id DESC")
    fun getFlashDeals(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE title LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    fun searchProducts(query: String): Flow<List<Product>>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product): Long

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("DELETE FROM products WHERE id < 200")
    suspend fun clearDemoProducts()

    @Query("DELETE FROM products")
    suspend fun clearAllProducts()

    // Reviews
    @Query("SELECT * FROM product_reviews WHERE productId = :productId ORDER BY id DESC")
    fun getReviewsForProduct(productId: Long): Flow<List<ProductReview>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ProductReview)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<ProductReview>)

    // Q&A
    @Query("SELECT * FROM product_qa WHERE productId = :productId ORDER BY id DESC")
    fun getQAForProduct(productId: Long): Flow<List<ProductQA>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQA(qa: ProductQA)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQAList(qas: List<ProductQA>)
}
