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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItem
import com.example.data.model.OrderStatus
import com.example.ui.theme.AmazonDarkHeader
import com.example.ui.theme.AmazonGreenStock
import com.example.ui.theme.AmazonOrange
import com.example.ui.theme.AmazonPrimeBlue
import com.example.ui.theme.AmazonTextPrimary
import com.example.ui.theme.AmazonTextSecondary
import com.example.ui.theme.AmazonYellowBuy
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.Locale

@Composable
fun OrdersScreen(
    orders: List<OrderEntity>,
    onStartShoppingClick: () -> Unit
) {
    val moshi = remember { Moshi.Builder().add(KotlinJsonAdapterFactory()).build() }
    val orderItemListType = Types.newParameterizedType(List::class.java, OrderItem::class.java)
    val orderItemAdapter = remember { moshi.adapter<List<OrderItem>>(orderItemListType) }

    if (orders.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEAEDED))
                .padding(24.dp)
                .testTag("empty_orders_screen"),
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
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = AmazonPrimeBlue,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "You have no orders yet",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmazonDarkHeader
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "When you place orders on Amazon, they will appear here with live tracking info.",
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
                        Text("Explore Best Sellers", fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
            .testTag("orders_screen_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders) { order ->
            val orderItems = remember(order.itemsJson) {
                try {
                    orderItemAdapter.fromJson(order.itemsJson) ?: emptyList()
                } catch (e: Exception) {
                    emptyList()
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_card_${order.orderId}"),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ORDER # ${order.orderId}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmazonTextSecondary
                            )
                            Text(
                                text = "Placed on ${order.orderDate}",
                                fontSize = 12.sp,
                                color = AmazonTextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AmazonGreenStock.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = order.status.label,
                                color = AmazonGreenStock,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Color.LightGray)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Order Progress Stepper Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OrderStatus.values().forEach { status ->
                            val isPassed = status.step <= order.status.step
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (isPassed) AmazonGreenStock else Color.LightGray),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isPassed) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = status.label,
                                    fontSize = 9.sp,
                                    fontWeight = if (isPassed) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isPassed) AmazonDarkHeader else AmazonTextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Estimated Delivery: ${order.estimatedDelivery}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmazonDarkHeader
                    )
                    Text(
                        text = "Tracking: ${order.trackingNumber}",
                        fontSize = 12.sp,
                        color = AmazonPrimeBlue
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Items List Preview
                    orderItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.quantity}x ${item.productTitle}",
                                fontSize = 13.sp,
                                color = AmazonTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", item.price)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmazonDarkHeader
                            )
                        }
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
                            text = "Total: $${String.format(Locale.US, "%.2f", order.totalAmount)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmazonDarkHeader
                        )

                        Row {
                            OutlinedButton(
                                onClick = { },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Track Package", fontSize = 11.sp, color = AmazonDarkHeader)
                            }
                        }
                    }
                }
            }
        }
    }
}
