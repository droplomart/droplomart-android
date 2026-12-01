package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.DeliveryZone
import com.example.data.model.Order
import com.example.data.model.PaymentMethod
import com.example.data.model.UserProfile
import java.util.Locale

@Composable
fun CheckoutScreen(
    userProfile: UserProfile,
    cartItems: List<CartItem>,
    appliedCoupon: Coupon?,
    selectedDeliveryZone: DeliveryZone,
    selectedPaymentMethod: PaymentMethod,
    isPlacingOrder: Boolean,
    isBangla: Boolean,
    isOtpVerified: Boolean = false,
    isSendingOtp: Boolean = false,
    isVerifyingOtp: Boolean = false,
    otpStatusMessage: String? = null,
    otpIsError: Boolean = false,
    onSendOtp: (String) -> Unit = {},
    onVerifyOtp: (String, String) -> Unit = { _, _ -> },
    onPhoneChanged: (String) -> Unit = {},
    onDeliveryZoneChange: (DeliveryZone) -> Unit,
    onPaymentMethodChange: (PaymentMethod) -> Unit,
    onPlaceOrder: (String, String, String, String, String, String, String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember(userProfile.fullName) { mutableStateOf(userProfile.fullName) }
    var phone by remember(userProfile.phone) { mutableStateOf(userProfile.phone) }
    var address by remember(userProfile.defaultAddress) { mutableStateOf(userProfile.defaultAddress) }
    var transactionId by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var hasRequestedOtp by remember { mutableStateOf(false) }

    val isNameValid = name.trim().length >= 2
    val cleanedPhone = phone.trim().replace("+88", "").replace(" ", "").replace("-", "")
    val isPhoneValid = cleanedPhone.length in 10..14
    val isAddressValid = address.trim().length >= 5
    val isFormComplete = isNameValid && isPhoneValid && isAddressValid

    val subtotal = cartItems.sumOf { it.price * it.quantity }
    val deliveryCharge = if (appliedCoupon?.discountType == "FREE_DELIVERY") 0.0 else selectedDeliveryZone.cost

    var discount = 0.0
    if (appliedCoupon != null) {
        when (appliedCoupon.discountType) {
            "FIXED" -> discount = appliedCoupon.discountValue
            "PERCENTAGE" -> {
                val calc = (subtotal * appliedCoupon.discountValue) / 100.0
                discount = minOf(calc, appliedCoupon.maxDiscount)
            }
            "FREE_DELIVERY" -> discount = selectedDeliveryZone.cost
        }
    }

    val grandTotal = maxOf(0.0, subtotal - discount + deliveryCharge)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("checkout_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isBangla) "অর্ডার চেকআউট" else "Secure Checkout",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "256-bit SSL Encrypted & Secure",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF16A34A)
                        )
                    }
                }
            }

            // 1. Delivery Details Form
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isBangla) "১. গ্রাহকের নাম ও ডেলিভারি ঠিকানা" else "1. Customer & Delivery Information",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(if (isBangla) "আপনার নাম *" else "Full Name *") },
                            placeholder = {
                                Text(
                                    text = if (isBangla) "যেমন: মোঃ করিম / Ahsan Habib" else "e.g. Ahsan Habib / Md. Karim",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it
                                onPhoneChanged(it)
                            },
                            label = { Text(if (isBangla) "মোবাইল নম্বর *" else "Mobile Number *") },
                            placeholder = {
                                Text(
                                    text = "01XXXXXXXXX",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            },
                            trailingIcon = {
                                if (isOtpVerified) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = Color(0xFF16A34A))
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_phone_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )

                        // OTP Verification Module
                        Spacer(modifier = Modifier.height(6.dp))

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isOtpVerified) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_otp_card")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isOtpVerified) {
                                                if (isBangla) "✓ মোবাইল নম্বর ভেরিফাইড" else "✓ Phone Number Verified"
                                            } else {
                                                if (isBangla) "মোবাইল নম্বর ওটিপি (OTP) যাচাই *" else "Mobile OTP Verification *"
                                            },
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isOtpVerified) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isOtpVerified) {
                                                if (isBangla) "অর্ডার প্লেস করার জন্য প্রস্তুত" else "Ready to place order"
                                            } else {
                                                if (isBangla) "৬-সংখ্যার কোড পেতে Send OTP চাপুন" else "Press Send OTP to receive 6-digit code"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Button(
                                        onClick = {
                                            hasRequestedOtp = true
                                            onSendOtp(cleanedPhone)
                                        },
                                        enabled = isPhoneValid && !isSendingOtp && !isOtpVerified,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006C4C)),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .height(38.dp)
                                            .testTag("checkout_send_otp_btn")
                                    ) {
                                        if (isSendingOtp) {
                                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (isBangla) "পাঠানো হচ্ছে..." else "Sending...", fontSize = 12.sp)
                                        } else {
                                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (hasRequestedOtp) "Resend OTP" else "Send OTP",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // 6-digit OTP Input and Verify button
                                if (!isOtpVerified) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = otpInput,
                                            onValueChange = {
                                                if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                                                    otpInput = it
                                                }
                                            },
                                            label = { Text(if (isBangla) "৬-ডিজিট OTP কোড *" else "6-Digit OTP *") },
                                            placeholder = { Text("123456") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("checkout_otp_input")
                                        )

                                        Button(
                                            onClick = { onVerifyOtp(cleanedPhone, otpInput) },
                                            enabled = otpInput.length == 6 && !isVerifyingOtp,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006C4C)),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .height(54.dp)
                                                .testTag("checkout_verify_otp_btn")
                                        ) {
                                            if (isVerifyingOtp) {
                                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                            } else {
                                                Text(
                                                    text = if (isBangla) "যাচাই করুন" else "Verify",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                // Status message / feedback
                                if (!otpStatusMessage.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = otpStatusMessage,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                        color = if (otpIsError) MaterialTheme.colorScheme.error else Color(0xFF16A34A),
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text(if (isBangla) "সম্পূর্ণ ডেলিভারি ঠিকানা *" else "Full Delivery Address *") },
                            placeholder = {
                                Text(
                                    text = if (isBangla) "বাসা নং, রোড নং, এলাকা, থানা, জেলা" else "House No, Road, Area, Thana / City",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            minLines = 2
                        )

                        if (!isFormComplete) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBangla) "অর্ডার সম্পন্ন করতে নাম, মোবাইল নম্বর এবং ঠিকানা পূরণ করুন" else "Please fill your name, phone number & address to proceed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 2. Delivery Zone Options (Inside Dhaka / Outside Dhaka)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color(0xFF006C4C), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBangla) "২. ডেলিভারি এলাকা" else "2. Delivery Zone",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        DeliveryZone.values().forEach { zone ->
                            val isSelected = selectedDeliveryZone == zone
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFF006C4C).copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.5.dp,
                                        color = if (isSelected) Color(0xFF006C4C) else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onDeliveryZoneChange(zone) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onDeliveryZoneChange(zone) }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = when (zone) {
                                                    DeliveryZone.INSIDE_DHAKA -> if (isBangla) "Inside Dhaka (ঢাকার ভেতরে)" else "Inside Dhaka"
                                                    DeliveryZone.OUTSIDE_DHAKA -> if (isBangla) "Outside Dhaka (ঢাকার বাইরে)" else "Outside Dhaka"
                                                },
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                            Text(
                                                text = "Time: ${zone.estimatedTime}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Text(
                                        text = if (zone.cost == 0.0) (if (isBangla) "ফ্রি" else "Free") else "৳${zone.cost.toInt()}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (zone.cost == 0.0) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Payment Method (Cash on Delivery Only)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Payments, contentDescription = null, tint = Color(0xFF006C4C), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBangla) "৩. পেমেন্ট মাধ্যম" else "3. Payment Method",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        PaymentMethodItem(
                            title = if (isBangla) "Cash on Delivery (ক্যাশ অন ডেলিভারি)" else "Cash on Delivery",
                            subtitle = if (isBangla) "পণ্য হাতে পেয়ে মূল্য পরিশোধ করুন" else "Pay upon product delivery",
                            icon = Icons.Default.Payments,
                            isSelected = true,
                            onClick = { onPaymentMethodChange(PaymentMethod.CASH_ON_DELIVERY) }
                        )
                    }
                }
            }

            // 4. Order Notes
            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (isBangla) "অর্ডার সংক্রান্ত নোট / বিশেষ নির্দেশনা (ঐচ্ছিক)" else "Order Notes / Instructions (Optional)") },
                    placeholder = { Text("e.g. Call before delivery...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 5. Final Calculation Recap
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        SummaryRow(label = "Cart Subtotal (${cartItems.sumOf { it.quantity }} items)", value = "৳${String.format(Locale.US, "%,.0f", subtotal)}")
                        if (discount > 0) {
                            SummaryRow(label = "Coupon Discount (${appliedCoupon?.code})", value = "-৳${String.format(Locale.US, "%,.0f", discount)}", valueColor = Color(0xFF16A34A))
                        }
                        SummaryRow(
                            label = if (isBangla) "ডেলিভারি চার্জ" else "Delivery Charge",
                            value = if (deliveryCharge == 0.0) (if (isBangla) "ফ্রি (৳০)" else "Free (৳0)") else "৳${String.format(Locale.US, "%,.0f", deliveryCharge)}",
                            valueColor = if (deliveryCharge == 0.0) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Payable:", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "৳${String.format(Locale.US, "%,.0f", grandTotal)}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Sticky Bottom Confirm Order Button
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                if (!isOtpVerified) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBangla) "অর্ডার সম্পন্ন করতে উপরে ওটিপি (OTP) কোড যাচাই করুন" else "Please verify OTP code above to enable Place Order",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFD97706)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Total Amount", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "৳${String.format(Locale.US, "%,.0f", grandTotal)}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Button(
                        onClick = {
                            onPlaceOrder(name.trim(), phone.trim(), userProfile.email, address.trim(), userProfile.cityDivision, transactionId, notes)
                        },
                        enabled = !isPlacingOrder && isFormComplete && isOtpVerified,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF006C4C),
                            disabledContainerColor = Color(0xFF9E9E9E)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("checkout_confirm_order_btn")
                    ) {
                        if (isPlacingOrder) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Processing...")
                        } else if (!isOtpVerified) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isBangla) "OTP যাচাই আবশ্যক" else "Verify OTP First", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isBangla) "Place Order (অর্ডার করুন)" else "Place Order", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentMethodItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color? = null,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(
                width = if (isSelected) 1.5.dp else 0.5.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = isSelected, onClick = onClick)
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = badgeColor ?: MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
