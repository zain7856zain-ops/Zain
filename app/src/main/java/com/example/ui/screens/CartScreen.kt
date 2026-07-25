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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.model.CartItem
import com.example.ui.components.PrimeBadge
import com.example.ui.components.QuantityPicker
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
fun CartScreen(
    cartItems: List<CartItem>,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onProceedToCheckout: () -> Unit,
    onProductClick: (String) -> Unit,
    onStartShoppingClick: () -> Unit
) {
    val subtotal = cartItems.sumOf { it.product.price * it.quantity }
    val totalCount = cartItems.sumOf { it.quantity }

    if (cartItems.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEAEDED))
                .padding(24.dp)
                .testTag("empty_cart_screen"),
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
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = null,
                        tint = AmazonOrange,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your Amazon Cart is empty",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmazonDarkHeader
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Shop today's deals, lightning offers, and millions of items with fast delivery.",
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
                            .testTag("start_shopping_button")
                    ) {
                        Text("Start Shopping Deals", fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
            .testTag("cart_screen")
    ) {
        // Free Delivery Qualified Header Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = AmazonGreenStock,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Your order qualifies for FREE Prime Shipping",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmazonGreenStock
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Subtotal Bar
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Subtotal ($totalCount items): ",
                            fontSize = 17.sp,
                            color = AmazonTextPrimary
                        )
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", subtotal)}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmazonDarkHeader
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Proceed to Checkout Button
                    Button(
                        onClick = onProceedToCheckout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("proceed_to_checkout_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmazonYellowBuy,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(23.dp)
                    ) {
                        Text(
                            text = "Proceed to Checkout ($totalCount items)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Cart Items List
        items(cartItems) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Thumbnail Box
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF7F8F8))
                                .clickable { onProductClick(item.product.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.product.brand,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmazonTextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.product.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                color = AmazonTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "$${String.format(Locale.US, "%.2f", item.product.price)}",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmazonTextPrimary
                            )

                            if (item.product.isPrime) {
                                Spacer(modifier = Modifier.height(2.dp))
                                PrimeBadge()
                            }

                            Text(
                                text = "In Stock",
                                fontSize = 12.sp,
                                color = AmazonGreenStock,
                                fontWeight = FontWeight.Medium
                            )

                            if (item.selectedColor.isNotEmpty()) {
                                Text(
                                    text = "Color: ${item.selectedColor}",
                                    fontSize = 12.sp,
                                    color = AmazonTextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quantity and Action Bar Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuantityPicker(
                            quantity = item.quantity,
                            onQuantityChange = { onUpdateQuantity(item.product.id, it) }
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onRemoveItem(item.product.id) },
                                modifier = Modifier.testTag("delete_cart_item_${item.product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete",
                                    tint = AmazonPriceRed
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
