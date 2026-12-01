package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.Order
import com.example.data.model.Product
import com.example.data.model.ProductQA
import com.example.data.model.ProductReview
import com.example.data.model.WishlistItem

@Database(
    entities = [
        Product::class,
        ProductReview::class,
        ProductQA::class,
        CartItem::class,
        WishlistItem::class,
        Order::class,
        Coupon::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DroploDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun orderDao(): OrderDao
    abstract fun couponDao(): CouponDao

    companion object {
        @Volatile
        private var INSTANCE: DroploDatabase? = null

        fun getDatabase(context: Context): DroploDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DroploDatabase::class.java,
                    "droplomart_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
