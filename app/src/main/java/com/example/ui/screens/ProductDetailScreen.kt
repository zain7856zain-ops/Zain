package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.ui.components.PrimeBadge
import com.example.ui.components.QuantityPicker
import com.example.ui.components.RatingBar
import com.example.ui.theme.AmazonDarkHeader
import com.example.ui.theme.AmazonGreenStock
import com.example.ui.theme.AmazonOrange
import com.example.ui.theme.AmazonPriceRed
import com.example.ui.theme.AmazonPrimeBlue
import com.example.ui.theme.AmazonTextPrimary
import com.example.ui.theme.AmazonTextSecondary
import com.example.ui.theme.AmazonYellowBuy
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.Locale

@Composable
fun ProductDetailScreen(
    product: Product?,
    isWishlisted: Boolean,
    onAddToCart: (String, Int, String) -> Unit,
    onBuyNow: (String, Int, String) -> Unit,
    onToggleWishlist: (String) -> Unit
) {
    if (product == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Product not found")
        }
        return
    }

    val moshi = remember { Moshi.Builder().add(KotlinJsonAdapterFactory()).build() }
    val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    val mapType = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)

    val highlights = remember(product) {
        try {
            moshi.adapter<List<String>>(stringListType).fromJson(product.highlightsJson) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    val specs = remember(product) {
        try {
            moshi.adapter<Map<String, String>>(mapType).fromJson(product.specMapJson) ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }

    val colorVariants = remember(product) {
        try {
            moshi.adapter<List<String>>(stringListType).fromJson(product.colorVariantsJson) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    var selectedColor by remember { mutableStateOf(colorVariants.firstOrNull() ?: "") }
    var selectedQuantity by remember { mutableIntStateOf(1) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("product_detail_screen")
    ) {
        // Brand & Share Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Visit the ${product.brand} Store",
                    color = AmazonPrimeBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Row {
                    IconButton(onClick = { }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = AmazonTextSecondary
                        )
                    }
                    IconButton(
                        onClick = { onToggleWishlist(product.id) },
                        modifier = Modifier.testTag("detail_wishlist_button")
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) AmazonPriceRed else AmazonTextSecondary
                        )
                    }
                }
            }
        }

        // Title
        item {
            Text(
                text = product.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = AmazonTextPrimary,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Rating Bar
        item {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RatingBar(rating = product.rating, reviewCount = product.reviewCount)
            }
        }

        // Hero Image Representation Canvas
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Color(0xFFF7F8F8)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = product.brand.uppercase(Locale.US),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AmazonDarkHeader
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = product.category.displayName,
                        fontSize = 14.sp,
                        color = AmazonTextSecondary
                    )
                }
            }
        }

        // Color Variant Selector
        if (colorVariants.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = "Color: $selectedColor",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmazonTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(colorVariants) { colorName ->
                            val isSelected = colorName == selectedColor
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) AmazonOrange.copy(alpha = 0.15f) else Color(0xFFF0F2F2))
                                    .border(
                                        2.dp,
                                        if (isSelected) AmazonOrange else Color.LightGray,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedColor = colorName }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = colorName,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = AmazonDarkHeader
                                )
                            }
                        }
                    }
                }
            }
        }

        // Price & Stock Box Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F8F8)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (product.originalPrice > product.price) {
                        val discount = (((product.originalPrice - product.price) / product.originalPrice) * 100).toInt()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(AmazonPriceRed)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "-$discount%",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", product.price)}",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmazonTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "List Price: $${String.format(Locale.US, "%.2f", product.originalPrice)}",
                            fontSize = 13.sp,
                            color = AmazonTextSecondary,
                            textDecoration = TextDecoration.LineThrough
                        )
                    } else {
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", product.price)}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmazonTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (product.isPrime) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PrimeBadge()
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "FREE One-Day Delivery",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmazonGreenStock
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "In Stock",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmazonGreenStock
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Quantity Selector
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quantity:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmazonTextPrimary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        QuantityPicker(
                            quantity = selectedQuantity,
                            onQuantityChange = { if (it in 1..10) selectedQuantity = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Add to Cart Button (Yellow)
                    Button(
                        onClick = { onAddToCart(product.id, selectedQuantity, selectedColor) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("detail_add_to_cart_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmazonYellowBuy,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(23.dp)
                    ) {
                        Text("Add to Cart", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Buy Now Button (Orange)
                    Button(
                        onClick = { onBuyNow(product.id, selectedQuantity, selectedColor) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("detail_buy_now_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmazonOrange,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(23.dp)
                    ) {
                        Text("Buy Now", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = AmazonTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Secure transaction • Ships from Amazon",
                            fontSize = 12.sp,
                            color = AmazonTextSecondary
                        )
                    }
                }
            }
        }

        // Product Description & Highlights
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "About this item",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmazonDarkHeader
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = product.description,
                    fontSize = 14.sp,
                    color = AmazonTextPrimary,
                    lineHeight = 20.sp
                )

                if (highlights.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    highlights.forEach { bullet ->
                        Row(modifier = Modifier.padding(vertical = 3.dp)) {
                            Text("• ", fontWeight = FontWeight.Bold, color = AmazonDarkHeader)
                            Text(
                                text = bullet,
                                fontSize = 13.sp,
                                color = AmazonTextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Specifications
        if (specs.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(
                        text = "Technical Specifications",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmazonDarkHeader
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    specs.forEach { (key, value) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF7F8F8))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = key,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmazonTextSecondary,
                                modifier = Modifier.weight(0.4f)
                            )
                            Text(
                                text = value,
                                fontSize = 13.sp,
                                color = AmazonTextPrimary,
                                modifier = Modifier.weight(0.6f)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }

        // Customer Reviews Summary
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Customer Reviews",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmazonDarkHeader
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RatingBar(rating = product.rating)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${product.rating} out of 5 stars",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "based on ${String.format(Locale.US, "%,d", product.reviewCount)} global ratings",
                    fontSize = 12.sp,
                    color = AmazonTextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Sample Review Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F8F8))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(AmazonPrimeBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("JD", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("John D.", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RatingBar(rating = 5.0f)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Exceeded my expectations!", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Text(
                            text = "Verified Purchase • Reviewed in the US",
                            fontSize = 11.sp,
                            color = AmazonOrange,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Fantastic product! Fast delivery with Prime, builds quality is superb, and works effortlessly out of the box. Highly recommended!",
                            fontSize = 13.sp,
                            color = AmazonTextPrimary
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
