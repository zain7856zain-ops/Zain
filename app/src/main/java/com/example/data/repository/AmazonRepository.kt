package com.example.data.repository

import com.example.data.local.CartDao
import com.example.data.local.OrderDao
import com.example.data.local.ProductDao
import com.example.data.local.WishlistDao
import com.example.data.model.CartItem
import com.example.data.model.CartItemEntity
import com.example.data.model.Category
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItem
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.WishlistItemEntity
import com.example.data.sample.SampleData
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AmazonRepository(
    private val productDao: ProductDao,
    private val cartDao: CartDao,
    private val wishlistDao: WishlistDao,
    private val orderDao: OrderDao
) {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val orderItemListType = Types.newParameterizedType(List::class.java, OrderItem::class.java)
    private val orderItemAdapter = moshi.adapter<List<OrderItem>>(orderItemListType)

    suspend fun checkAndSeedDatabase() {
        if (productDao.getProductCount() == 0) {
            productDao.insertProducts(SampleData.sampleProducts)
        }
    }

    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val lightningDeals: Flow<List<Product>> = productDao.getLightningDeals()

    fun getProductById(id: String): Flow<Product?> = productDao.getProductById(id)

    fun searchProducts(query: String, category: Category): Flow<List<Product>> {
        return combine(productDao.getAllProducts()) { productsArray ->
            val products = productsArray[0]
            products.filter { product ->
                val matchesCategory = (category == Category.ALL || product.category == category)
                val matchesQuery = query.isBlank() ||
                        product.title.contains(query, ignoreCase = true) ||
                        product.brand.contains(query, ignoreCase = true) ||
                        product.description.contains(query, ignoreCase = true)
                matchesCategory && matchesQuery
            }
        }
    }

    val cartItems: Flow<List<CartItem>> = combine(
        cartDao.getCartItems(),
        productDao.getAllProducts()
    ) { entities, products ->
        val productMap = products.associateBy { it.id }
        entities.mapNotNull { entity ->
            val product = productMap[entity.productId] ?: return@mapNotNull null
            CartItem(product = product, quantity = entity.quantity, selectedColor = entity.selectedColor)
        }
    }

    val wishlistProductIds: Flow<List<String>> = combine(
        wishlistDao.getWishlistItems()
    ) { entities ->
        entities[0].map { it.productId }
    }

    val allOrders: Flow<List<OrderEntity>> = orderDao.getAllOrders()

    suspend fun addToCart(productId: String, quantity: Int = 1, selectedColor: String = "") {
        cartDao.upsertCartItem(
            CartItemEntity(productId = productId, quantity = quantity, selectedColor = selectedColor)
        )
    }

    suspend fun updateCartQuantity(productId: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.deleteCartItem(productId)
        } else {
            cartDao.updateQuantity(productId, newQuantity)
        }
    }

    suspend fun removeFromCart(productId: String) {
        cartDao.deleteCartItem(productId)
    }

    suspend fun toggleWishlist(productId: String, isWishlisted: Boolean) {
        if (isWishlisted) {
            wishlistDao.removeFromWishlist(productId)
        } else {
            wishlistDao.addToWishlist(WishlistItemEntity(productId = productId))
        }
    }

    fun isWishlisted(productId: String): Flow<Boolean> = wishlistDao.isWishlisted(productId)

    suspend fun placeOrder(
        items: List<CartItem>,
        totalAmount: Double,
        address: String,
        paymentMethod: String
    ): String {
        val orderId = "114-" + (1000000..9999999).random() + "-" + (1000000..9999999).random()
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        val today = dateFormat.format(Date())
        val estDelivery = dateFormat.format(Date(System.currentTimeMillis() + 86400000L * 2)) // 2 days

        val orderItems = items.map {
            OrderItem(
                productId = it.product.id,
                productTitle = it.product.title,
                price = it.product.price,
                quantity = it.quantity,
                brand = it.product.brand
            )
        }

        val jsonItems = orderItemAdapter.toJson(orderItems) ?: "[]"

        val order = OrderEntity(
            orderId = orderId,
            orderDate = today,
            totalAmount = totalAmount,
            status = OrderStatus.ORDERED,
            shippingAddress = address,
            paymentMethod = paymentMethod,
            itemsJson = jsonItems,
            trackingNumber = "TBA" + (100000000000L..999999999999L).random(),
            estimatedDelivery = estDelivery
        )

        orderDao.insertOrder(order)
        cartDao.clearCart()
        return orderId
    }
}
