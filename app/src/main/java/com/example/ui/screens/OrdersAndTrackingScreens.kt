package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.ui.components.SteadfastTimelineView
import java.util.Locale

@Composable
fun OrderSuccessScreen(
    order: Order,
    onTrackOrder: (Order) -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("order_success_screen"),
        contentPadding = PaddingValues(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Celebration Icon
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Surface(
                shape = CircleShape,
                color = Color(0xFFE8F5E9),
                modifier = Modifier.size(90.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF006C4C),
                        modifier = Modifier.size(56.dp)
                    )
                }
            }
        }

        // Title & Order ID
        item {
            Text(
                text = "🎉 Order Placed Successfully!",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Thank you, ${order.customerName}! Your order has been registered on DroploMart (Invoice: ${order.orderId}) and forwarded to the fulfillment partner for packaging.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        // Order & Consignment Details Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Invoice / Order ID", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(order.orderId, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE8F5E9)) {
                            Text(
                                text = order.paymentStatus,
                                color = Color(0xFF2E7D32),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val idLabel = if (order.steadfastConsignmentId.isNotBlank()) "Consignment Tracking ID" else "Fulfillment Status"
                            val idValue = if (order.steadfastConsignmentId.isNotBlank()) order.steadfastConsignmentId else "Processing & Packaging (প্রসেসিং চলছে)"
                            Text(idLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(idValue, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF006C4C))
                        }
                        IconButton(
                            onClick = {
                                val toCopy = if (order.steadfastConsignmentId.isNotBlank()) order.steadfastConsignmentId else order.orderId
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Order ID", toCopy)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Copied: $toCopy", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Delivery Address: ${order.deliveryAddress}, ${order.cityDivision}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Total Paid/Payable: ৳${String.format(Locale.US, "%,.0f", order.totalAmount)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Action Buttons
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onTrackOrder(order) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006C4C)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Track Order Progress", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onContinueShopping,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Continue Shopping")
                }
            }
        }
    }
}

@Composable
fun OrdersListScreen(
    orders: List<Order>,
    isBangla: Boolean,
    isSyncing: Boolean = false,
    onSyncAll: () -> Unit = {},
    onOrderClick: (Order) -> Unit,
    onDeleteOrder: (String) -> Unit = {},
    onCancelOrder: (String) -> Unit = {},
    onShopNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(orders.size) {
        if (orders.isNotEmpty()) {
            onSyncAll()
        }
    }

    if (orders.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.size(90.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = if (isBangla) "আপনার কোনো অর্ডার নেই" else "No Orders Placed Yet",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isBangla) 
                        "এই ডিভাইস থেকে আপনি যে অর্ডারগুলো করবেন সেগুলো এখানে সংরক্ষিত ও ট্র্যাক করা যাবে।" 
                    else 
                        "Orders placed from this device will appear here for live tracking and history.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onShopNowClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBangla) "কেনাকাটা শুরু করুন" else "Start Shopping", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .testTag("orders_list_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBangla) "আমার অর্ডার ও ট্র্যাকিং" else "My Orders & Tracking",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isBangla) "মোট ${orders.size} টি অর্ডার" else "${orders.size} Total Orders",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = onSyncAll,
                        enabled = !isSyncing,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Syncing...", fontSize = 12.sp, maxLines = 1)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isBangla) "লাইভ সিঙ্ক" else "Live Sync", fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }

            items(orders, key = { it.orderId }) { order ->
                OrderItemCard(
                    order = order,
                    onClick = { onOrderClick(order) }
                )
            }
        }
    }
}

@Composable
fun OrderItemCard(
    order: Order,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(order.orderId, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    when (order.orderStatus) {
                        OrderStatus.CANCELLED -> {
                            Text("❌ অর্ডারটি বাতিল করা হয়েছে (Cancelled)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFC62828))
                        }
                        OrderStatus.ON_HOLD -> {
                            Text("⏸️ অর্ডার সাময়িক স্থগিত (On Hold)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD97706))
                        }
                        OrderStatus.PENDING_PAYMENT -> {
                            Text("💳 পেমেন্ট ভেরিফিকেশন চলছে (Pending Payment)", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4F46E5))
                        }
                        OrderStatus.SCHEDULE_DELIVERY -> {
                            Text("📅 ডেলিভারি শিডিউল করা হয়েছে (Scheduled)", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0284C7))
                        }
                        OrderStatus.PROCESSING -> {
                            Text("📦 প্রসেসিং ও প্যাকেজিং চলছে (Processing)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFEA580C))
                        }
                        OrderStatus.SHIPPED -> {
                            val cId = if (order.steadfastConsignmentId.isNotBlank()) " (${order.steadfastConsignmentId})" else ""
                            Text("🚚 কুরিয়ারে হস্তান্তর করা হয়েছে$cId", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0288D1))
                        }
                        OrderStatus.DELIVERED -> {
                            Text("✅ ডেলিভারি সম্পন্ন হয়েছে (Complete)", style = MaterialTheme.typography.labelSmall, color = Color(0xFF16A34A))
                        }
                        OrderStatus.PENDING -> {
                            Text("⏳ অর্ডার কনফার্মেশনের অপেক্ষায় (Pending)", style = MaterialTheme.typography.labelSmall, color = Color(0xFF7E22CE))
                        }
                        OrderStatus.RETURN_REQUESTED -> {
                            Text("↩️ রিটার্ন অনুরোধ পর্যালোচনায়", style = MaterialTheme.typography.labelSmall, color = Color(0xFFC62828))
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (order.orderStatus) {
                        OrderStatus.DELIVERED -> Color(0xFFDCFCE7)
                        OrderStatus.SHIPPED -> Color(0xFFE0F2FE)
                        OrderStatus.PROCESSING -> Color(0xFFFFEDD5)
                        OrderStatus.PENDING -> Color(0xFFF3E8FF)
                        OrderStatus.ON_HOLD -> Color(0xFFFEF3C7)
                        OrderStatus.PENDING_PAYMENT -> Color(0xFFEEF2FF)
                        OrderStatus.SCHEDULE_DELIVERY -> Color(0xFFE0F2FE)
                        OrderStatus.CANCELLED, OrderStatus.RETURN_REQUESTED -> Color(0xFFFEE2E2)
                    }
                ) {
                    Text(
                        text = when (order.orderStatus) {
                            OrderStatus.CANCELLED -> "CANCELLED"
                            OrderStatus.DELIVERED -> "COMPLETE"
                            OrderStatus.SHIPPED -> "SHIPPED"
                            OrderStatus.PROCESSING -> "PROCESSING"
                            OrderStatus.ON_HOLD -> "ON HOLD"
                            OrderStatus.PENDING_PAYMENT -> "PENDING PAYMENT"
                            OrderStatus.SCHEDULE_DELIVERY -> "SCHEDULED"
                            OrderStatus.PENDING -> "PENDING"
                            OrderStatus.RETURN_REQUESTED -> "RETURNED"
                        },
                        color = when (order.orderStatus) {
                            OrderStatus.DELIVERED -> Color(0xFF15803D)
                            OrderStatus.SHIPPED -> Color(0xFF0369A1)
                            OrderStatus.PROCESSING -> Color(0xFFC2410C)
                            OrderStatus.ON_HOLD -> Color(0xFFB45309)
                            OrderStatus.PENDING_PAYMENT -> Color(0xFF4338CA)
                            OrderStatus.SCHEDULE_DELIVERY -> Color(0xFF0284C7)
                            OrderStatus.PENDING -> Color(0xFF7E22CE)
                            OrderStatus.CANCELLED, OrderStatus.RETURN_REQUESTED -> Color(0xFFB91C1C)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(10.dp))

            // Order items brief list
            order.items.take(2).forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${item.quantity}x ${item.productTitle}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "৳${String.format(Locale.US, "%,.0f", item.unitPrice * item.quantity)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            if (order.items.size > 2) {
                Text("+${order.items.size - 2} more items...", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total: ৳${String.format(Locale.US, "%,.0f", order.totalAmount)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.primary
                )

                FilledTonalButton(
                    onClick = onClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding
                ) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Track Parcel", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun OrderTrackingScreen(
    order: Order,
    isSyncing: Boolean = false,
    onSyncClick: () -> Unit = {},
    onCancelOrder: ((String) -> Unit)? = null,
    onDeleteOrder: ((String) -> Unit)? = null,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LaunchedEffect(order.orderId) {
        onSyncClick()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("order_tracking_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Tracking (${order.orderId})",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                        Text(
                            text = if (order.steadfastConsignmentId.isNotBlank() && order.courierName.isNotBlank()) "Courier: ${order.courierName}" else "Delivery: DroploMart Dropship Fulfillment",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF006C4C)
                        )
                    }
                }

                // Live Sync Button
                IconButton(
                    onClick = onSyncClick,
                    enabled = !isSyncing
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync Live Status",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Cancelled Alert Banner if Order is cancelled
        if (order.orderStatus == OrderStatus.CANCELLED) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFC62828),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "এই অর্ডারটি বাতিল করা হয়েছে (Cancelled)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFC62828)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "অর্ডার সংক্রান্ত যেকোনো সহায়তার জন্য নিচের হোয়াটসঅ্যাপ সাপোর্টে যোগাযোগ করতে পারেন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB71C1C)
                            )
                        }
                    }
                }
            }
        }

        // Steadfast Timeline Component
        item {
            SteadfastTimelineView(order = order)
        }

        // Ordered Items List
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Items in this Shipment", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(10.dp))

                    order.items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                AsyncImage(
                                    model = item.imageUrl,
                                    contentDescription = item.productTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.productTitle, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1)
                                if (item.selectedVariant.isNotBlank()) {
                                    Text(item.selectedVariant, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("Qty: ${item.quantity} × ৳${item.unitPrice.toInt()}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Paid/Payable Amount:", fontWeight = FontWeight.Bold)
                        Text("৳${order.totalAmount.toInt()}", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // WhatsApp Help / Return / Order Assistance Support Card
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF25D366),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "অর্ডার বাতিল, রিটার্ন বা সহায়তা হেল্পলাইন",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF075E54)
                            )
                            Text(
                                text = "Official DroploMart Support Desk",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "অর্ডার বাতিল করতে চাইলে, ঠিকানা পরিবর্তন করতে অথবা পণ্য সংক্রান্ত কোনো সমস্যা বা রিটার্ন করতে চাইলে সরাসরি আমাদের অফিসিয়াল হোয়াটসঅ্যাপ সাপোর্ট টিমে মেসেজ দিন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1B5E20)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            try {
                                val msg = "আসসালামু আলাইকুম DroploMart টিম, আমার অর্ডার ID #${order.orderId} সম্পর্কিত সহায়তা / বাতিল / রিটার্ন প্রয়োজন।"
                                val uri = Uri.parse("https://api.whatsapp.com/send?phone=8801775209956&text=${Uri.encode(msg)}")
                                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "হোয়াটসঅ্যাপ ওপেন করা যায়নি। নম্বর: +8801775209956", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "WhatsApp এ মেসেজ দিন (+8801775209956)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
