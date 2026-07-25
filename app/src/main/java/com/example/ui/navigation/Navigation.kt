package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmazonDarkHeader
import com.example.ui.theme.AmazonOrange
import com.example.ui.theme.AmazonSlateHeader

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Search : Screen("search", "Browse", Icons.Default.Search)
    object Wishlist : Screen("wishlist", "Saved", Icons.Default.FavoriteBorder)
    object Orders : Screen("orders", "Orders", Icons.Default.LocalShipping)
    object Profile : Screen("profile", "You", Icons.Default.PersonOutline)

    object ProductDetail : Screen("product_detail/{productId}", "Product Detail", Icons.Default.Home) {
        fun createRoute(productId: String) = "product_detail/$productId"
    }

    object Cart : Screen("cart", "Cart", Icons.Default.Home)
    object Checkout : Screen("checkout", "Checkout", Icons.Default.Home)
}

val bottomNavScreens = listOf(
    Screen.Home,
    Screen.Search,
    Screen.Wishlist,
    Screen.Orders,
    Screen.Profile
)

@Composable
fun AmazonBottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = AmazonDarkHeader,
        contentColor = Color.White
    ) {
        bottomNavScreens.forEach { screen ->
            val selected = currentRoute == screen.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(screen.route) },
                icon = {
                    Icon(
                        imageVector = screen.icon,
                        contentDescription = screen.title
                    )
                },
                label = {
                    Text(
                        text = screen.title,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AmazonOrange,
                    selectedTextColor = AmazonOrange,
                    unselectedIconColor = Color.LightGray,
                    unselectedTextColor = Color.LightGray,
                    indicatorColor = AmazonSlateHeader
                ),
                modifier = Modifier.testTag("nav_tab_${screen.route}")
            )
        }
    }
}
