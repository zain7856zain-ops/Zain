package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.CartItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.Product
import com.example.data.model.RoomConverters
import com.example.data.model.WishlistItemEntity

@Database(
    entities = [Product::class, CartItemEntity::class, WishlistItemEntity::class, OrderEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "amazon_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
