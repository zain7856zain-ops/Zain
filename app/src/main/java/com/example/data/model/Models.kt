package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

enum class Category(val displayName: String) {
    ALL("All Categories"),
    DEALS("Deals & Savings"),
    ELECTRONICS("Electronics"),
    FASHION("Fashion & Apparel"),
    HOME("Home & Kitchen"),
    BOOKS("Books"),
    BEAUTY("Beauty & Care"),
    SPORTS("Sports & Outdoors")
}

data class Review(
    val reviewerName: String,
    val rating: Float,
    val date: String,
    val title: String,
    val comment: String,
    val verifiedPurchase: Boolean = true
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: String,
    val title: String,
    val brand: String,
    val category: Category,
    val price: Double,
    val originalPrice: Double,
    val rating: Float,
    val reviewCount: Int,
    val isPrime: Boolean = true,
    val isLightningDeal: Boolean = false,
    val dealDiscountPercent: Int = 0,
    val dealProgress: Float = 0.7f, // % claimed for lightning deal
    val deliverySpeedDays: Int = 1, // 1 = Tomorrow, 2 = 2-Day
    val inStock: Boolean = true,
    val description: String,
    val highlightsJson: String = "[]", // JSON list of bullet points
    val specMapJson: String = "{}", // JSON key-value specs
    val colorVariantsJson: String = "[]",
    val reviewsJson: String = "[]",
    val imageUrl: String = ""
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val quantity: Int,
    val selectedColor: String = "",
    val addedTimestamp: Long = System.currentTimeMillis()
)

data class CartItem(
    val product: Product,
    val quantity: Int,
    val selectedColor: String = ""
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val productId: String,
    val addedTimestamp: Long = System.currentTimeMillis()
)

enum class OrderStatus(val label: String, val step: Int) {
    ORDERED("Order Placed", 1),
    SHIPPED("Shipped", 2),
    OUT_FOR_DELIVERY("Out for Delivery", 3),
    DELIVERED("Delivered", 4)
}

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val orderDate: String,
    val totalAmount: Double,
    val status: OrderStatus,
    val shippingAddress: String,
    val paymentMethod: String,
    val itemsJson: String, // JSON list of OrderItem
    val trackingNumber: String,
    val estimatedDelivery: String
)

data class OrderItem(
    val productId: String,
    val productTitle: String,
    val price: Double,
    val quantity: Int,
    val brand: String
)

// Converters for Room
class RoomConverters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val reviewListType = Types.newParameterizedType(List::class.java, Review::class.java)
    private val orderItemListType = Types.newParameterizedType(List::class.java, OrderItem::class.java)

    @TypeConverter
    fun fromCategory(category: Category): String = category.name

    @TypeConverter
    fun toCategory(value: String): Category = try {
        Category.valueOf(value)
    } catch (e: Exception) {
        Category.ELECTRONICS
    }

    @TypeConverter
    fun fromOrderStatus(status: OrderStatus): String = status.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus = try {
        OrderStatus.valueOf(value)
    } catch (e: Exception) {
        OrderStatus.ORDERED
    }
}
