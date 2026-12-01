package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.SteadfastTrackingLog

@Composable
fun SteadfastTimelineView(
    order: Order,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasCourierConsignment = order.steadfastConsignmentId.isNotBlank()
    val courierDisplayName = order.courierName.ifBlank { "DroploMart Delivery" }.replace("Steadfast Courier", "DroploMart Delivery", ignoreCase = true)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Courier / Logistics Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF006C4C).copy(alpha = 0.15f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = null,
                                tint = Color(0xFF006C4C),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = courierDisplayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = when (order.orderStatus) {
                                    OrderStatus.CANCELLED, OrderStatus.RETURN_REQUESTED -> Color(0xFFFFEBEE)
                                    OrderStatus.DELIVERED -> Color(0xFFDCFCE7)
                                    OrderStatus.SHIPPED -> Color(0xFFE0F2FE)
                                    OrderStatus.PROCESSING -> Color(0xFFFFEDD5)
                                    OrderStatus.ON_HOLD -> Color(0xFFFEF3C7)
                                    OrderStatus.PENDING_PAYMENT -> Color(0xFFEEF2FF)
                                    OrderStatus.SCHEDULE_DELIVERY -> Color(0xFFE0F2FE)
                                    OrderStatus.PENDING -> Color(0xFFF3E8FF)
                                }
                            ) {
                                Text(
                                    text = when (order.orderStatus) {
                                        OrderStatus.CANCELLED -> "CANCELLED"
                                        OrderStatus.DELIVERED -> "COMPLETE"
                                        OrderStatus.SHIPPED -> "IN TRANSIT"
                                        OrderStatus.PROCESSING -> "PACKAGING"
                                        OrderStatus.ON_HOLD -> "ON HOLD"
                                        OrderStatus.PENDING_PAYMENT -> "PENDING PAYMENT"
                                        OrderStatus.SCHEDULE_DELIVERY -> "SCHEDULED"
                                        OrderStatus.PENDING -> "PENDING"
                                        OrderStatus.RETURN_REQUESTED -> "RETURNED"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 9.sp
                                    ),
                                    color = when (order.orderStatus) {
                                        OrderStatus.CANCELLED, OrderStatus.RETURN_REQUESTED -> Color(0xFFB91C1C)
                                        OrderStatus.DELIVERED -> Color(0xFF15803D)
                                        OrderStatus.SHIPPED -> Color(0xFF0369A1)
                                        OrderStatus.PROCESSING -> Color(0xFFC2410C)
                                        OrderStatus.ON_HOLD -> Color(0xFFB45309)
                                        OrderStatus.PENDING_PAYMENT -> Color(0xFF4338CA)
                                        OrderStatus.SCHEDULE_DELIVERY -> Color(0xFF0284C7)
                                        OrderStatus.PENDING -> Color(0xFF7E22CE)
                                    },
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (hasCourierConsignment) "Consignment: ${order.steadfastConsignmentId}" else "Invoice: ${order.orderId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = {
                        val toCopy = if (hasCourierConsignment) order.steadfastConsignmentId else order.orderId
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("ID", toCopy)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "${if (hasCourierConsignment) "Consignment" else "Invoice"} ID copied!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy ID",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // Courier Rider Information card if assigned and out for delivery
            if ((order.orderStatus == OrderStatus.SHIPPED || order.orderStatus == OrderStatus.DELIVERED) &&
                order.courierRiderPhone.isNotBlank() && !order.courierRiderPhone.contains("000000")) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Delivery Rider",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Hotline: ${order.courierRiderPhone}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${order.courierRiderPhone}")).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "রাইডারকে কল করা যায়নি", Toast.LENGTH_SHORT).show()
                                }
                            },
                            contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Call Rider", fontSize = 12.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Timeline Steps
            Text(
                text = "Tracking History",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            val logs = if (order.trackingLogs.isNotEmpty()) {
                order.trackingLogs
            } else {
                listOf(
                    SteadfastTrackingLog("Order Placed", "Order placed on DroploMart (${order.orderId})", "Today", "DroploMart System", true),
                    SteadfastTrackingLog("Processing & Packaging", "Fulfillment partner preparing package", "In Progress", "Partner Warehouse", false)
                )
            }

            logs.forEachIndexed { index, log ->
                TimelineNodeItem(
                    log = log,
                    isLast = index == logs.size - 1,
                    isCurrent = index == logs.size - 1 && order.orderStatus != OrderStatus.DELIVERED
                )
            }
        }
    }
}

@Composable
private fun TimelineNodeItem(
    log: SteadfastTrackingLog,
    isLast: Boolean,
    isCurrent: Boolean
) {
    val isCancelLog = log.status.contains("Cancel", ignoreCase = true) || log.status.contains("বাতিল", ignoreCase = true)

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Node Dot & Line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCancelLog -> Color(0xFFC62828)
                            log.isCompleted -> Color(0xFF006C4C)
                            isCurrent -> Color(0xFFFF6D00)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                    )
            ) {
                if (isCancelLog) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                } else if (log.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(
                            if (isCancelLog) Color(0xFFC62828).copy(alpha = 0.5f)
                            else if (log.isCompleted) Color(0xFF006C4C).copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Content
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = log.status,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (log.isCompleted || isCurrent) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (log.isCompleted || isCurrent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = log.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = log.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (log.hubLocation.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShareLocation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = log.hubLocation,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
