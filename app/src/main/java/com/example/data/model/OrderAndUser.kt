package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class OrderStatus(val displayName: String, val banglaName: String) {
    PENDING("Pending", "পেন্ডিং (অপেক্ষারত)"),
    ON_HOLD("On Hold", "অন হোল্ড (সাময়িক স্থগিত)"),
    PENDING_PAYMENT("Pending Payment", "পেমেন্ট অপেক্ষারত"),
    SCHEDULE_DELIVERY("Schedule Delivery", "ডেলিভারি শিডিউল করা হয়েছে"),
    PROCESSING("Processing & Packaging", "প্রসেসিং ও প্যাকেজিং চলছে"),
    SHIPPED("Shipped & In Transit", "কুরিয়ারে হস্তান্তর (চলমান)"),
    DELIVERED("Complete / Delivered", "ডেলিভারি সম্পন্ন (Complete)"),
    CANCELLED("Cancelled", "অর্ডার বাতিল (Cancelled)"),
    RETURN_REQUESTED("Return Requested", "রিটার্ন অনুরোধ")
}

enum class PaymentMethod(val displayName: String, val providerName: String) {
    CASH_ON_DELIVERY("Cash on Delivery (ক্যাশ অন ডেলিভারি)", "COD"),
    BKASH("bKash Online (বিকাশ)", "bKash Direct Gateway"),
    NAGAD("Nagad (নগদ)", "Nagad Payment Gateway"),
    ROCKET("Rocket (রকেট)", "DBBL Rocket"),
    SSL_COMMERZ("Debit / Credit Card (কার্ড পেমেন্ট)", "SSLCommerz Gateway")
}

enum class DeliveryZone(val zoneName: String, val cost: Double, val estimatedTime: String) {
    INSIDE_DHAKA("Inside Dhaka", 0.0, "24 - 48 Hours"),
    OUTSIDE_DHAKA("Outside Dhaka", 0.0, "48 - 72 Hours")
}

data class OrderItemSummary(
    val productId: Long,
    val productTitle: String,
    val quantity: Int,
    val unitPrice: Double,
    val selectedVariant: String = "",
    val imageUrl: String = ""
)

data class SteadfastTrackingLog(
    val status: String,
    val description: String,
    val timestamp: String,
    val hubLocation: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey
    val orderId: String, // e.g. "DM-2026-8491"
    val deviceId: String = "", // Device-based ID to ensure orders belong strictly to the purchasing device
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String = "",
    val deliveryAddress: String,
    val cityDivision: String,
    val deliveryZone: DeliveryZone,
    val deliveryCharge: Double,
    val subtotal: Double,
    val discountAmount: Double = 0.0,
    val totalAmount: Double,
    val paymentMethod: PaymentMethod,
    val paymentStatus: String = "Pending", // "Paid", "Pending", "Advance Delivery Paid (৳100)"
    val transactionId: String = "",
    val orderStatus: OrderStatus = OrderStatus.PENDING,
    val courierName: String = "DroploMart Delivery",
    val steadfastConsignmentId: String = "", // e.g. "SF-9841203"
    val steadfastTrackingCode: String = "",
    val courierRiderPhone: String = "01700-000000",
    val items: List<OrderItemSummary> = emptyList(),
    val trackingLogs: List<SteadfastTrackingLog> = emptyList(),
    val orderNotes: String = "",
    val orderTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "coupons")
data class Coupon(
    @PrimaryKey
    val code: String, // e.g. "DROPLO100", "EID2026", "FREESHIP"
    val title: String,
    val description: String,
    val discountType: String, // "FIXED", "PERCENTAGE", "FREE_DELIVERY"
    val discountValue: Double,
    val minSpend: Double = 0.0,
    val maxDiscount: Double = 500.0,
    val isActive: Boolean = true
)

data class UserProfile(
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val defaultAddress: String = "",
    val cityDivision: String = "Dhaka",
    val alternativeAddress: String = "",
    val loyaltyPoints: Int = 50,
    val isAdmin: Boolean = false
)
