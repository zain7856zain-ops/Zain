package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.CartItem
import com.example.data.model.Category
import com.example.data.model.OrderEntity
import com.example.data.model.Product
import com.example.data.repository.AmazonRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AmazonViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = AmazonRepository(
        productDao = db.productDao(),
        cartDao = db.cartDao(),
        wishlistDao = db.wishlistDao(),
        orderDao = db.orderDao()
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(Category.ALL)
    val selectedCategory: StateFlow<Category> = _selectedCategory.asStateFlow()

    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }
    }

    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lightningDeals: StateFlow<List<Product>> = repository.lightningDeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchResults: StateFlow<List<Product>> = combine(
        _searchQuery,
        _selectedCategory
    ) { query, category ->
        Pair(query, category)
    }.flatMapLatest { (query, category) ->
        repository.searchProducts(query, category)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistProductIds: StateFlow<List<String>> = repository.wishlistProductIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: Category) {
        _selectedCategory.value = category
    }

    fun getProductById(id: String): FlowProductHolder {
        return FlowProductHolder(repository.getProductById(id))
    }

    fun addToCart(productId: String, quantity: Int = 1, selectedColor: String = "") {
        viewModelScope.launch {
            repository.addToCart(productId, quantity, selectedColor)
            _userMessage.emit("Added to Cart")
        }
    }

    fun updateCartQuantity(productId: String, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, quantity)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
            _userMessage.emit("Removed from Cart")
        }
    }

    fun toggleWishlist(productId: String) {
        viewModelScope.launch {
            val isCurrentlyWishlisted = wishlistProductIds.value.contains(productId)
            repository.toggleWishlist(productId, isCurrentlyWishlisted)
            val msg = if (isCurrentlyWishlisted) "Removed from Saved Items" else "Saved to Your List"
            _userMessage.emit(msg)
        }
    }

    fun placeOrder(address: String, paymentMethod: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            val items = cartItems.value
            if (items.isEmpty()) return@launch

            val subtotal = items.sumOf { it.product.price * it.quantity }
            val total = subtotal * 1.08 // plus tax
            val orderId = repository.placeOrder(items, total, address, paymentMethod)
            _userMessage.emit("Order placed successfully! Order ID: #$orderId")
            onSuccess(orderId)
        }
    }
}

class FlowProductHolder(val flow: kotlinx.coroutines.flow.Flow<Product?>)
