package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Category
import com.example.data.model.Product
import com.example.ui.components.PrimeBadge
import com.example.ui.components.RatingBar
import com.example.ui.theme.AmazonDarkHeader
import com.example.ui.theme.AmazonGreenStock
import com.example.ui.theme.AmazonOrange
import com.example.ui.theme.AmazonPriceRed
import com.example.ui.theme.AmazonPrimeBlue
import com.example.ui.theme.AmazonTextPrimary
import com.example.ui.theme.AmazonTextSecondary
import com.example.ui.theme.AmazonYellowBuy
import java.util.Locale

@Composable
fun SearchScreen(
    searchResults: List<Product>,
    searchQuery: String,
    selectedCategory: Category,
    wishlistIds: List<String>,
    onCategorySelect: (Category) -> Unit,
    onProductClick: (String) -> Unit,
    onAddToCart: (String) -> Unit,
    onToggleWishlist: (String) -> Unit
) {
    var primeOnlyFilter by remember { mutableStateOf(false) }
    var fourStarsOnlyFilter by remember { mutableStateOf(false) }

    val filteredList = searchResults.filter { product ->
        val matchesPrime = !primeOnlyFilter || product.isPrime
        val matchesStars = !fourStarsOnlyFilter || product.rating >= 4.0f
        matchesPrime && matchesStars
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAEDED))
            .testTag("search_screen")
    ) {
        // Filter Chips Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Prime Filter Chip
            item {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (primeOnlyFilter) AmazonPrimeBlue.copy(alpha = 0.2f) else Color(0xFFF0F2F2))
                        .border(
                            1.dp,
                            if (primeOnlyFilter) AmazonPrimeBlue else Color.LightGray,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { primeOnlyFilter = !primeOnlyFilter }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("filter_prime_chip")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (primeOnlyFilter) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = AmazonPrimeBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = "prime",
                            color = AmazonPrimeBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // 4+ Stars Filter Chip
            item {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (fourStarsOnlyFilter) AmazonOrange.copy(alpha = 0.2f) else Color(0xFFF0F2F2))
                        .border(
                            1.dp,
                            if (fourStarsOnlyFilter) AmazonOrange else Color.LightGray,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { fourStarsOnlyFilter = !fourStarsOnlyFilter }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("filter_4star_chip")
                ) {
                    Text(
                        text = "4★ & Up",
                        color = AmazonDarkHeader,
                        fontWeight = if (fourStarsOnlyFilter) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
            }

            items(Category.values()) { category ->
                val isSelected = category == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) AmazonDarkHeader else Color(0xFFF0F2F2))
                        .clickable { onCategorySelect(category) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = category.displayName,
                        color = if (isSelected) Color.White else AmazonTextPrimary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Search Stats / Query Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = if (searchQuery.isBlank()) "Showing ${filteredList.size} results in ${selectedCategory.displayName}"
                else "Results for \"$searchQuery\" (${filteredList.size})",
                fontSize = 13.sp,
                color = AmazonTextSecondary,
                fontWeight = FontWeight.Medium
            )
        }

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = AmazonTextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No matching products found",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmazonDarkHeader
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try adjusting your search terms or category filters.",
                        fontSize = 13.sp,
                        color = AmazonTextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredList) { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProductClick(product.id) }
                            .testTag("search_result_item_${product.id}"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Product Image Representation
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFF7F8F8)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = product.brand,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AmazonTextSecondary
                                    )
                                    Text(
                                        text = product.category.name.take(6),
                                        fontSize = 9.sp,
                                        color = AmazonTextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = AmazonTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 18.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                RatingBar(rating = product.rating, reviewCount = product.reviewCount)

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "$${String.format(Locale.US, "%.2f", product.price)}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AmazonTextPrimary
                                    )
                                    if (product.originalPrice > product.price) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "$${String.format(Locale.US, "%.2f", product.originalPrice)}",
                                            fontSize = 12.sp,
                                            color = AmazonTextSecondary,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                    }
                                }

                                if (product.isPrime) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        PrimeBadge()
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "FREE One-Day",
                                            fontSize = 11.sp,
                                            color = AmazonGreenStock,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(AmazonYellowBuy)
                                        .clickable { onAddToCart(product.id) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Add to Cart",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
