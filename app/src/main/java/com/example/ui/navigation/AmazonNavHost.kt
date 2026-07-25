package com.example.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.AmazonHeaderBar
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.WishlistScreen
import com.example.viewmodel.AmazonViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AmazonAppContainer(
    viewModel: AmazonViewModel,
    navController: NavHostController = rememberNavController()
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val products by viewModel.allProducts.collectAsState()
    val lightningDeals by viewModel.lightningDeals.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val wishlistIds by viewModel.wishlistProductIds.collectAsState()
    val orders by viewModel.orders.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.userMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val totalCartCount = cartItems.sumOf { it.quantity }
    val isBottomBarVisible = currentRoute in bottomNavScreens.map { it.route }
    val showBackButton = currentRoute == Screen.Cart.route ||
            currentRoute == Screen.Checkout.route ||
            currentRoute?.startsWith("product_detail") == true

    Scaffold(
        topBar = {
            AmazonHeaderBar(
                searchQuery = searchQuery,
                onSearchQueryChange = { query ->
                    viewModel.updateSearchQuery(query)
                    if (query.isNotEmpty() && currentRoute != Screen.Search.route) {
                        navController.navigate(Screen.Search.route)
                    }
                },
                cartItemCount = totalCartCount,
                onCartClick = { navController.navigate(Screen.Cart.route) },
                onSearchSubmit = { navController.navigate(Screen.Search.route) },
                showBackButton = showBackButton,
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            if (isBottomBarVisible) {
                AmazonBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    products = products,
                    lightningDeals = lightningDeals,
                    wishlistIds = wishlistIds,
                    selectedCategory = selectedCategory,
                    onCategorySelect = { category ->
                        viewModel.selectCategory(category)
                        navController.navigate(Screen.Search.route)
                    },
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                    onAddToCart = { productId ->
                        viewModel.addToCart(productId)
                    },
                    onToggleWishlist = { productId ->
                        viewModel.toggleWishlist(productId)
                    }
                )
            }

            composable(Screen.Search.route) {
                SearchScreen(
                    searchResults = searchResults,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory,
                    wishlistIds = wishlistIds,
                    onCategorySelect = { category ->
                        viewModel.selectCategory(category)
                    },
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                    onAddToCart = { productId ->
                        viewModel.addToCart(productId)
                    },
                    onToggleWishlist = { productId ->
                        viewModel.toggleWishlist(productId)
                    }
                )
            }

            composable(
                route = Screen.ProductDetail.route,
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId") ?: ""
                val productHolder = remember(productId) { viewModel.getProductById(productId) }
                val product by productHolder.flow.collectAsState(initial = null)
                val isWishlisted = wishlistIds.contains(productId)

                ProductDetailScreen(
                    product = product,
                    isWishlisted = isWishlisted,
                    onAddToCart = { id, qty, color ->
                        viewModel.addToCart(id, qty, color)
                    },
                    onBuyNow = { id, qty, color ->
                        viewModel.addToCart(id, qty, color)
                        navController.navigate(Screen.Checkout.route)
                    },
                    onToggleWishlist = { id ->
                        viewModel.toggleWishlist(id)
                    }
                )
            }

            composable(Screen.Cart.route) {
                CartScreen(
                    cartItems = cartItems,
                    onUpdateQuantity = { productId, qty ->
                        viewModel.updateCartQuantity(productId, qty)
                    },
                    onRemoveItem = { productId ->
                        viewModel.removeFromCart(productId)
                    },
                    onProceedToCheckout = {
                        navController.navigate(Screen.Checkout.route)
                    },
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                    onStartShoppingClick = {
                        navController.navigate(Screen.Home.route)
                    }
                )
            }

            composable(Screen.Checkout.route) {
                CheckoutScreen(
                    cartItems = cartItems,
                    onPlaceOrder = { address, paymentMethod ->
                        viewModel.placeOrder(address, paymentMethod) { orderId ->
                            navController.navigate(Screen.Orders.route) {
                                popUpTo(Screen.Home.route)
                            }
                        }
                    }
                )
            }

            composable(Screen.Wishlist.route) {
                WishlistScreen(
                    allProducts = products,
                    wishlistIds = wishlistIds,
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                    onAddToCart = { productId ->
                        viewModel.addToCart(productId)
                    },
                    onRemoveFromWishlist = { productId ->
                        viewModel.toggleWishlist(productId)
                    },
                    onStartShoppingClick = {
                        navController.navigate(Screen.Home.route)
                    }
                )
            }

            composable(Screen.Orders.route) {
                OrdersScreen(
                    orders = orders,
                    onStartShoppingClick = {
                        navController.navigate(Screen.Home.route)
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    onNavigateToOrders = { navController.navigate(Screen.Orders.route) },
                    onNavigateToWishlist = { navController.navigate(Screen.Wishlist.route) }
                )
            }
        }
    }
}
