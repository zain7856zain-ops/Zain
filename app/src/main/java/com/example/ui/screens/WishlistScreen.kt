package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.ui.components.PrimeBadge
import com.example.ui.components.RatingBar
import com.example.ui.theme.AmazonDarkHeader
import com.example.ui.theme.AmazonOrange
import com.example.ui.theme.AmazonPriceRed
import com.example.ui.theme.AmazonTextPrimary
import com.example.ui.theme.AmazonTextSecondary
import com.example.ui.theme.AmazonYellowBuy
import java.util.Locale

@Composable
fun WishlistScreen(
    allProducts: List<Product>,
    wishlistIds: List<String>,
    onProductClick: (String) -> Unit,
    onAddToCart: (String) -> Unit,
    onRemoveFromWishlist: (String) -> Unit,
    onStartShoppingClick: () -> Unit
) {
    val wishlistedProducts = allProducts.filter { wishlistIds.contains(it.id) }

    if (wishlistedProducts.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEAEDED))
                .padding(24.dp)
                .testTag("empty_wishlist_screen"),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = AmazonPriceRed,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your Saved List is empty",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmazonDarkHeader
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Save items you love by tapping the heart icon on any product page.",
                        fontSize = 13.sp,
                        color = AmazonTextSecondary
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onStartShoppingClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmazonYellowBuy,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text("Discover Products", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAEDED))
            .padding(12.dp)
            .testTag("wishlist_screen_list"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Your Saved Items (${wishlistedProducts.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AmazonDarkHeader,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        items(wishlistedProducts) { product ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onProductClick(product.id) },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFF7F8F8)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = product.brand,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmazonTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.title,
                            fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        RatingBar(rating = product.rating)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", product.price)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmazonTextPrimary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AmazonYellowBuy)
                                    .clickable { onAddToCart(product.id) }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Move to Cart",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }

                            IconButton(onClick = { onRemoveFromWishlist(product.id) }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Remove",
                                    tint = AmazonPriceRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
