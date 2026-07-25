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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CartItem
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
fun CheckoutScreen(
    cartItems: List<CartItem>,
    onPlaceOrder: (String, String) -> Unit
) {
    var selectedAddress by remember { mutableStateOf("123 Fifth Ave, Apt 4B, New York, NY 10001") }
    var selectedPaymentMethod by remember { mutableStateOf("Visa ending in 4242") }

    val subtotal = cartItems.sumOf { it.product.price * it.quantity }
    val tax = subtotal * 0.08
    val shipping = 0.00
    val total = subtotal + tax + shipping

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAEDED))
            .padding(12.dp)
            .testTag("checkout_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Step 1: Shipping Address Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = AmazonOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "1. Delivery Address",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmazonDarkHeader
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF7F8F8))
                            .border(1.dp, AmazonOrange, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "Alex Johnson",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = selectedAddress,
                                fontSize = 13.sp,
                                color = AmazonTextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Default Address • Phone: (555) 019-2831",
                                fontSize = 11.sp,
                                color = AmazonPrimeBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Step 2: Payment Method Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CreditCard,
                            contentDescription = null,
                            tint = AmazonOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "2. Payment Method",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmazonDarkHeader
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val options = listOf("Visa ending in 4242", "Amazon Pay Balance ($120.00)", "Cash on Delivery")
                    options.forEach { option ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedPaymentMethod = option }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = (selectedPaymentMethod == option),
                                onClick = { selectedPaymentMethod = option },
                                colors = RadioButtonDefaults.colors(selectedColor = AmazonOrange)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = option,
                                fontSize = 14.sp,
                                fontWeight = if (selectedPaymentMethod == option) FontWeight.Bold else FontWeight.Normal,
                                color = AmazonTextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Step 3: Order Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "3. Order Summary",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmazonDarkHeader
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Items (${cartItems.sumOf { it.quantity }}):", color = AmazonTextSecondary, fontSize = 13.sp)
                        Text("$${String.format(Locale.US, "%.2f", subtotal)}", fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Shipping & Handling:", color = AmazonTextSecondary, fontSize = 13.sp)
                        Text("FREE", color = AmazonGreenStock, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Estimated Tax (8%):", color = AmazonTextSecondary, fontSize = 13.sp)
                        Text("$${String.format(Locale.US, "%.2f", tax)}", fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = Color.LightGray)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Order Total:",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmazonPriceRed
                        )
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", total)}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmazonPriceRed
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onPlaceOrder(selectedAddress, selectedPaymentMethod) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("place_order_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmazonYellowBuy,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Place Your Order and Pay",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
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
