package com.example.data.repository

import android.util.Log
import com.example.data.local.DroploDatabase
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.DeliveryZone
import com.example.data.model.Order
import com.example.data.model.OrderItemSummary
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.ProductQA
import com.example.data.model.ProductReview
import com.example.data.model.SteadfastTrackingLog
import com.example.data.model.UserProfile
import com.example.data.model.WishlistItem
import com.example.data.remote.DroploApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import android.content.Context
import com.example.data.local.DeviceStorage
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class DroploRepository(
    private val database: DroploDatabase,
    private val context: Context? = null
) {

    private val productDao = database.productDao()
    private val cartDao = database.cartDao()
    private val wishlistDao = database.wishlistDao()
    private val orderDao = database.orderDao()
    private val couponDao = database.couponDao()

    val apiClient = DroploApiClient

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile = _userProfile.asStateFlow()

    private val _apiSyncStatus = MutableStateFlow("Initialized")
    val apiSyncStatus = _apiSyncStatus.asStateFlow()

    private val _categories = MutableStateFlow<List<com.example.data.model.CategoryItem>>(SeedData.categories)
    val categories: StateFlow<List<com.example.data.model.CategoryItem>> = _categories.asStateFlow()

    private val _heroBanners = MutableStateFlow<List<com.example.data.model.HeroBannerItem>>(
        listOf(
            com.example.data.model.HeroBannerItem(
                id = "banner_1",
                title = "New Collection Recrsi RE-NY060 200 Hours",
                subtitle = "Bluetooth Neckband • Ultra Long Battery",
                tag = "ORDER NOW",
                startColorHex = 0xFF1E3C72,
                endColorHex = 0xFF2A5298,
                imageUrl = "https://droplomart.com.bd/product/images/363565557pro_mainRecrsi%20RE-NY060%20200%20Hours%20Bluetooth%20Neckband.jpg"
            ),
            com.example.data.model.HeroBannerItem(
                id = "banner_2",
                title = "Grand Festival Mega Sale 2026",
                subtitle = "Up to 70% OFF on Top Brands & Electronics",
                tag = "USE COUPON: EID2026",
                startColorHex = 0xFF006C4C,
                endColorHex = 0xFF004D34,
                imageUrl = "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=600&q=80"
            ),
            com.example.data.model.HeroBannerItem(
                id = "banner_3",
                title = "Fast Delivery in 24 Hours",
                subtitle = "Safe Doorstep Cash on Delivery Across Bangladesh",
                tag = "FREE DELIVERY",
                startColorHex = 0xFFFF6D00,
                endColorHex = 0xFFBF360C,
                imageUrl = "https://images.unsplash.com/photo-1526367790999-0150786686a2?w=600&q=80"
            )
        )
    )
    val heroBanners: StateFlow<List<com.example.data.model.HeroBannerItem>> = _heroBanners.asStateFlow()

    suspend fun checkAndSeedDatabase() = withContext(Dispatchers.IO) {
        // Clear any old mock demo products and mock sample orders
        productDao.clearDemoProducts()
        orderDao.deleteLegacySampleOrders()
        orderDao.deleteOrder("DROPLO3249")
        orderDao.deleteOrder("DM-2026-9281")
        orderDao.deleteOrder("DM-2026-7734")

        // Clean out legacy / foreign orders so that newly installed devices have 0 orders
        try {
            val currentDevId = context?.let { DeviceStorage.getDeviceId(it) } ?: ""
            val placedOrderIds = context?.let { DeviceStorage.getPlacedOrderIds(it) } ?: emptySet()
            val existingOrders = orderDao.getAllOrdersDirect()
            for (ord in existingOrders) {
                val isForeignOrLegacy = ord.orderId == "DROPLO3249" ||
                    ord.orderId.startsWith("DM-2026-9281") ||
                    ord.orderId.startsWith("DM-2026-7734") ||
                    (currentDevId.isNotBlank() && ord.deviceId.isNotBlank() && ord.deviceId != currentDevId && !placedOrderIds.contains(ord.orderId)) ||
                    (currentDevId.isNotBlank() && ord.deviceId.isBlank() && !placedOrderIds.contains(ord.orderId))
                if (isForeignOrLegacy) {
                    orderDao.deleteOrder(ord.orderId)
                    Log.d("DroploRepository", "Cleaned legacy/foreign order: ${ord.orderId}")
                }
            }
        } catch (e: Exception) {
            Log.w("DroploRepository", "Error cleaning legacy orders: ${e.message}")
        }

        // Sanitize existing orders: remove fake generated SF- consignment IDs
        try {
            val existingOrders = orderDao.getAllOrdersDirect()
            for (ord in existingOrders) {
                if (ord.steadfastConsignmentId.startsWith("SF-")) {
                    val sanitizedLogs = ord.trackingLogs.filter { !it.status.contains("Steadfast Courier Assigned", ignoreCase = true) }
                    val cleanOrder = ord.copy(
                        steadfastConsignmentId = "",
                        steadfastTrackingCode = "",
                        courierName = "",
                        courierRiderPhone = "",
                        trackingLogs = if (sanitizedLogs.isNotEmpty()) sanitizedLogs else listOf(
                            SteadfastTrackingLog(
                                status = "Order Placed (${ord.orderId})",
                                description = "Order confirmed on DroploMart. Forwarded to fulfillment partner for packaging.",
                                timestamp = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(ord.orderTimestamp)),
                                hubLocation = "DroploMart Central System",
                                isCompleted = true
                            )
                        )
                    )
                    orderDao.updateOrder(cleanOrder)
                }
            }
        } catch (e: Exception) {
            Log.w("DroploRepository", "Error sanitizing orders: ${e.message}")
        }

        // Always upsert curated initial products to ensure up-to-date categories
        productDao.insertProducts(SeedData.initialProducts)

        val count = productDao.getProductCount()
        if (count <= SeedData.initialProducts.size) {
            couponDao.insertCoupons(SeedData.initialCoupons)
            productDao.insertReviews(SeedData.initialReviews)
            productDao.insertQAList(SeedData.initialQAs)
        }
        // Attempt automatic background sync with remote REST API
        fetchAndSyncAllData()
    }

    /**
     * Fetches products, categories, and sliders from Laravel API and updates cache
     */
    suspend fun fetchAndSyncAllData(): Result<List<Product>> = withContext(Dispatchers.IO) {
        _apiSyncStatus.value = "Syncing live data from droplomart.com..."

        // 1. Fetch Products
        val productResult = DroploApiClient.fetchProducts()
        productResult.onSuccess { remoteProducts ->
            if (remoteProducts.isNotEmpty()) {
                productDao.insertProducts(remoteProducts)
            }
        }

        // 2. Fetch Categories from Laravel endpoints (/api/get/all/category)
        try {
            val catResult = DroploApiClient.fetchCategories()
            catResult.onSuccess { liveCats ->
                if (liveCats.isNotEmpty()) {
                    _categories.value = liveCats
                }
            }
        } catch (e: Exception) {
            // keep fallback categories
        }

        // 3. Fetch Sliders from Laravel endpoints (/api/sliders)
        try {
            val sliderResult = DroploApiClient.fetchSliders()
            sliderResult.onSuccess { liveSliders ->
                if (liveSliders.isNotEmpty()) {
                    val domainBanners = liveSliders.mapIndexed { idx, dto ->
                        com.example.data.model.HeroBannerItem(
                            id = dto.id?.toString() ?: "slider_$idx",
                            title = dto.title ?: "Special Offer",
                            subtitle = dto.subtitle ?: "Shop today at Droplomart",
                            tag = dto.tag ?: "ORDER NOW",
                            startColorHex = if (idx % 2 == 0) 0xFF1E3C72 else 0xFF006C4C,
                            endColorHex = if (idx % 2 == 0) 0xFF2A5298 else 0xFF004D34,
                            imageUrl = dto.resolveImageUrl(),
                            actionUrl = dto.link ?: dto.actionUrl ?: ""
                        )
                    }
                    _heroBanners.value = domainBanners
                }
            }
        } catch (e: Exception) {
            // keep fallback banners
        }

        if (productResult.isSuccess) {
            _apiSyncStatus.value = "Synced live from droplomart.com"
        } else {
            _apiSyncStatus.value = "Connected (Offline cache active)"
        }

        productResult
    }

    suspend fun fetchAndSyncProductsFromApi(): Result<List<Product>> = fetchAndSyncAllData()

    // Products
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val featuredProducts: Flow<List<Product>> = productDao.getFeaturedProducts()
    val bestSellerProducts: Flow<List<Product>> = productDao.getBestSellerProducts()
    val flashDeals: Flow<List<Product>> = productDao.getFlashDeals()

    fun getProductById(id: Long): Flow<Product?> = productDao.getProductById(id)
    suspend fun getProductByIdDirect(id: Long): Product? = productDao.getProductByIdDirect(id)

    fun searchProducts(query: String): Flow<List<Product>> = productDao.searchProducts(query)

    suspend fun insertOrUpdateProduct(product: Product): Long = withContext(Dispatchers.IO) {
        if (product.id == 0L) {
            productDao.insertProduct(product)
        } else {
            productDao.updateProduct(product)
            product.id
        }
    }

    suspend fun deleteProduct(product: Product) = withContext(Dispatchers.IO) {
        productDao.deleteProduct(product)
    }

    // Reviews & Q&A
    fun getProductReviews(productId: Long): Flow<List<ProductReview>> = productDao.getReviewsForProduct(productId)
    fun getProductQAs(productId: Long): Flow<List<ProductQA>> = productDao.getQAForProduct(productId)

    suspend fun addReview(productId: Long, rating: Float, comment: String) = withContext(Dispatchers.IO) {
        val review = ProductReview(
            productId = productId,
            userName = _userProfile.value.fullName,
            rating = rating,
            comment = comment,
            date = "Just now",
            isVerifiedPurchase = true
        )
        productDao.insertReview(review)
    }

    suspend fun addQuestion(productId: Long, question: String) = withContext(Dispatchers.IO) {
        val qa = ProductQA(
            productId = productId,
            question = question,
            askedBy = _userProfile.value.fullName,
            date = "Just now"
        )
        productDao.insertQA(qa)
    }

    // Cart
    val cartItems: Flow<List<CartItem>> = cartDao.getAllCartItems()
    val totalCartCount: Flow<Int?> = cartDao.getTotalCartCount()

    suspend fun addToCart(
        product: Product,
        selectedSize: String = "",
        selectedColor: String = "",
        quantity: Int = 1
    ) = withContext(Dispatchers.IO) {
        val existing = cartDao.getCartItem(product.id, selectedSize, selectedColor)
        if (existing != null) {
            cartDao.updateCartItem(existing.copy(quantity = existing.quantity + quantity))
        } else {
            val newItem = CartItem(
                productId = product.id,
                productTitle = product.title,
                brand = product.brand,
                imageUrl = product.imageUrls.firstOrNull() ?: "",
                selectedSize = selectedSize,
                selectedColor = selectedColor,
                price = product.discountPrice,
                originalPrice = product.basePrice,
                quantity = quantity
            )
            cartDao.insertCartItem(newItem)
        }
    }

    suspend fun updateCartQuantity(cartItem: CartItem, newQuantity: Int) = withContext(Dispatchers.IO) {
        if (newQuantity <= 0) {
            cartDao.deleteCartItem(cartItem)
        } else {
            cartDao.updateCartItem(cartItem.copy(quantity = newQuantity))
        }
    }

    suspend fun removeCartItem(cartItem: CartItem) = withContext(Dispatchers.IO) {
        cartDao.deleteCartItem(cartItem)
    }

    suspend fun clearCart() = withContext(Dispatchers.IO) {
        cartDao.clearCart()
    }

    // Wishlist
    val wishlistItems: Flow<List<WishlistItem>> = wishlistDao.getAllWishlistItems()
    fun isInWishlist(productId: Long): Flow<Boolean> = wishlistDao.isInWishlist(productId)

    suspend fun toggleWishlist(product: Product) = withContext(Dispatchers.IO) {
        val inWish = wishlistDao.isInWishlistDirect(product.id)
        if (inWish) {
            wishlistDao.deleteWishlistByProductId(product.id)
        } else {
            wishlistDao.insertWishlist(
                WishlistItem(
                    productId = product.id,
                    productTitle = product.title,
                    brand = product.brand,
                    imageUrl = product.imageUrls.firstOrNull() ?: "",
                    price = product.discountPrice,
                    originalPrice = product.basePrice,
                    rating = product.rating
                )
            )
        }
    }

    // Coupons
    val activeCoupons: Flow<List<Coupon>> = couponDao.getAllActiveCoupons()

    suspend fun validateCoupon(code: String, subtotal: Double): Result<Coupon> = withContext(Dispatchers.IO) {
        // প্রথমে real website (droplomart.com) থেকে যাচাই করার চেষ্টা করবে
        val liveResult = DroploApiClient.fetchCouponValidation(code, subtotal)
        if (liveResult.isSuccess) {
            val data = liveResult.getOrNull()
            if (data != null) {
                if (data.valid) {
                    val liveCoupon = Coupon(
                        code = data.code ?: code.trim().uppercase(Locale.getDefault()),
                        title = "Coupon ${data.code}",
                        description = data.message,
                        discountType = when (data.discountType) {
                            "percentage" -> "PERCENTAGE"
                            "fixed" -> "FIXED"
                            else -> "FIXED"
                        },
                        discountValue = data.discountValue,
                        minSpend = 0.0, // সার্ভার আগেই min-spend চেক করে ফেলেছে
                        maxDiscount = data.discountAmount,
                        isActive = true
                    )
                    return@withContext Result.success(liveCoupon)
                } else {
                    return@withContext Result.failure(Exception(data.message.ifBlank { "Invalid or expired coupon code" }))
                }
            }
        }

        // ইন্টারনেট না থাকলে বা API fail করলে, App-এর local (offline) coupon list-এ fallback করবে
        val coupon = couponDao.getCouponByCode(code.trim().uppercase(Locale.getDefault()))
        if (coupon == null || !coupon.isActive) {
            Result.failure(Exception("Invalid or expired coupon code"))
        } else if (subtotal < coupon.minSpend) {
            Result.failure(Exception("Minimum order amount of ৳${coupon.minSpend.toInt()} required for this coupon"))
        } else {
            Result.success(coupon)
        }
    }

    // Orders & Checkout (Device-based: only orders placed by this device are shown)
    val allOrders: Flow<List<Order>> = orderDao.getAllOrders().map { list ->
        val currentDevId = context?.let { DeviceStorage.getDeviceId(it) } ?: ""
        val placedIds = context?.let { DeviceStorage.getPlacedOrderIds(it) } ?: emptySet()

        // Strict device-based filter: exclude rogue/sample DROPLO3249 and foreign device orders
        val deviceOrders = list.filter { ord ->
            ord.orderId != "DROPLO3249" &&
            !ord.orderId.startsWith("DM-2026-9281") &&
            !ord.orderId.startsWith("DM-2026-7734") && (
                (currentDevId.isNotBlank() && ord.deviceId.isNotBlank() && ord.deviceId == currentDevId) ||
                placedIds.contains(ord.orderId)
            )
        }

        // Deduplicate: If any DROPLO order exists with same amount/customer, filter out matching DM- temporary orders
        val droploOrders = deviceOrders.filter { it.orderId.startsWith("DROPLO", ignoreCase = true) }
        deviceOrders.filter { ord ->
            if (ord.orderId.startsWith("DM-")) {
                val hasMatchingDroplo = droploOrders.any { droplo ->
                    droplo.totalAmount == ord.totalAmount && droplo.customerPhone == ord.customerPhone
                }
                !hasMatchingDroplo
            } else {
                true
            }
        }
    }
    fun getOrderById(orderId: String): Flow<Order?> = orderDao.getOrderById(orderId)

    suspend fun placeOrder(
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        deliveryAddress: String,
        cityDivision: String,
        deliveryZone: DeliveryZone,
        items: List<CartItem>,
        appliedCoupon: Coupon?,
        paymentMethod: PaymentMethod,
        transactionId: String = "",
        notes: String = "",
        deviceId: String = ""
    ): Result<Order> = withContext(Dispatchers.IO) {
        try {
            val subtotal = items.sumOf { it.price * it.quantity }
            val deliveryCharge = if (appliedCoupon?.discountType == "FREE_DELIVERY") 0.0 else deliveryZone.cost

            var discount = 0.0
            if (appliedCoupon != null) {
                when (appliedCoupon.discountType) {
                    "FIXED" -> discount = appliedCoupon.discountValue
                    "PERCENTAGE" -> {
                        val calc = (subtotal * appliedCoupon.discountValue) / 100.0
                        discount = minOf(calc, appliedCoupon.maxDiscount)
                    }
                    "FREE_DELIVERY" -> discount = deliveryZone.cost
                }
            }

            val total = maxOf(0.0, subtotal - discount + deliveryCharge)
            val orderNumber = (1000 + Random.nextInt(9000))
            val orderId = "DM-2026-$orderNumber"

            val timeFormat = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
            val currentTime = timeFormat.format(Date())

            val initialLogs = listOf(
                SteadfastTrackingLog(
                    status = "Order Placed (অর্ডার গৃহীত হয়েছে)",
                    description = "Order registered on DroploMart. Forwarding to fulfillment partner for packaging.",
                    timestamp = currentTime,
                    hubLocation = "DroploMart Admin System",
                    isCompleted = true
                ),
                SteadfastTrackingLog(
                    status = "Processing & Packaging (প্রসেসিং ও প্যাকেজিং)",
                    description = "Order details transferred to dropship supplier. Preparing parcel for dispatch.",
                    timestamp = "In Progress",
                    hubLocation = "Fulfillment Partner Hub",
                    isCompleted = false
                ),
                SteadfastTrackingLog(
                    status = "Courier Handover & Dispatch (কুরিয়ারে হস্তান্তর)",
                    description = "Partner will hand over parcel to courier and update consignment tracking.",
                    timestamp = "Pending Handover",
                    hubLocation = "Courier Dispatch Center",
                    isCompleted = false
                ),
                SteadfastTrackingLog(
                    status = "Out for Delivery (ডেলিভারি)",
                    description = "Estimated delivery within ${deliveryZone.estimatedTime} to $deliveryAddress",
                    timestamp = "Upcoming",
                    hubLocation = "${deliveryZone.zoneName} Delivery Point",
                    isCompleted = false
                )
            )

            val orderItemsSummary = items.map {
                val variantDesc = buildString {
                    if (it.selectedSize.isNotBlank()) append("Size: ${it.selectedSize} ")
                    if (it.selectedColor.isNotBlank()) append("Color: ${it.selectedColor}")
                }
                OrderItemSummary(
                    productId = it.productId,
                    productTitle = it.productTitle,
                    quantity = it.quantity,
                    unitPrice = it.price,
                    selectedVariant = variantDesc.trim(),
                    imageUrl = it.imageUrl
                )
            }

            val paymentStatus = when (paymentMethod) {
                PaymentMethod.CASH_ON_DELIVERY -> "Cash on Delivery (Pending)"
                PaymentMethod.BKASH -> "Paid via bKash (TrxID: ${transactionId.ifBlank { "BK${Random.nextInt(100000, 999999)}" }})"
                PaymentMethod.NAGAD -> "Paid via Nagad (TrxID: ${transactionId.ifBlank { "NG${Random.nextInt(100000, 999999)}" }})"
                PaymentMethod.ROCKET -> "Paid via Rocket"
                PaymentMethod.SSL_COMMERZ -> "Paid via SSLCommerz Card Gateway"
            }

            // Transmit order live to DroploMart server / Admin Dashboard first
            var finalOrderId = orderId
            var finalLogs = initialLogs

            try {
                // Mandatory call to /api/checkout sending device_id in request body
                val apiCheckoutResult = DroploApiClient.submitApiCheckout(
                    deviceId = deviceId,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    customerEmail = customerEmail,
                    deliveryAddress = deliveryAddress,
                    cityDivision = cityDivision,
                    deliveryZone = deliveryZone,
                    items = items,
                    paymentMethod = paymentMethod,
                    transactionId = transactionId,
                    notes = notes,
                    discountAmount = discount,
                    totalAmount = total
                )

                if (apiCheckoutResult.isSuccess) {
                    val apiInvoice = apiCheckoutResult.getOrNull()
                    if (!apiInvoice.isNullOrBlank()) {
                        finalOrderId = apiInvoice
                        Log.d("DroploRepository", "Order successfully registered via /api/checkout with device_id $deviceId: $apiInvoice")
                    }
                }

                // Also sync with website session and admin live table
                val syncResult = DroploApiClient.submitLiveOrder(
                    customerName = customerName,
                    customerPhone = customerPhone,
                    customerEmail = customerEmail,
                    deliveryAddress = deliveryAddress,
                    deliveryZone = deliveryZone,
                    items = items,
                    paymentMethod = paymentMethod,
                    transactionId = transactionId,
                    notes = notes,
                    discountAmount = discount,
                    totalAmount = total,
                    deviceId = deviceId
                )
                if (syncResult.isSuccess) {
                    val serverInvoice = syncResult.getOrNull()
                    if (!serverInvoice.isNullOrBlank() && serverInvoice.startsWith("DROPLO", ignoreCase = true)) {
                        finalOrderId = serverInvoice
                    }
                }

                if (finalOrderId.startsWith("DROPLO", ignoreCase = true)) {
                    finalLogs = listOf(
                        SteadfastTrackingLog(
                            status = "Order Placed & Live Invoiced ($finalOrderId)",
                            description = "Order confirmed on live admin server (Invoice: $finalOrderId). Forwarded to partner.",
                            timestamp = currentTime,
                            hubLocation = "DroploMart Admin Panel",
                            isCompleted = true
                        )
                    ) + initialLogs.drop(1)
                    Log.d("DroploRepository", "Order successfully placed on live server: $finalOrderId")
                }
            } catch (e: Exception) {
                Log.w("DroploRepository", "Remote order sync exception: ${e.message}")
            }

            val effectiveDeviceId = if (deviceId.isNotBlank()) deviceId else context?.let { DeviceStorage.getDeviceId(it) } ?: ""

            val finalOrder = Order(
                orderId = finalOrderId,
                deviceId = effectiveDeviceId,
                customerName = customerName,
                customerPhone = customerPhone,
                customerEmail = customerEmail,
                deliveryAddress = deliveryAddress,
                cityDivision = cityDivision,
                deliveryZone = deliveryZone,
                deliveryCharge = deliveryCharge,
                subtotal = subtotal,
                discountAmount = discount,
                totalAmount = total,
                paymentMethod = paymentMethod,
                paymentStatus = paymentStatus,
                transactionId = transactionId,
                orderStatus = OrderStatus.PENDING,
                courierName = "",
                steadfastConsignmentId = "",
                steadfastTrackingCode = "",
                courierRiderPhone = "",
                items = orderItemsSummary,
                trackingLogs = finalLogs,
                orderNotes = notes
            )

            // Insert ONLY ONE single finalized order into database
            orderDao.insertOrder(finalOrder)
            cartDao.clearCart()

            // Record this order as explicitly placed by this device
            context?.let {
                DeviceStorage.recordPlacedOrder(it, finalOrderId)
                if (finalOrderId != orderId) {
                    DeviceStorage.recordPlacedOrder(it, orderId)
                }
            }

            // Deduplicate: If there is any old temporary DM- order matching this exact order, remove it
            try {
                val allOrders = orderDao.getAllOrdersDirect()
                for (oldOrd in allOrders) {
                    if (oldOrd.orderId.startsWith("DM-") && oldOrd.totalAmount == total && oldOrd.customerPhone == customerPhone) {
                        orderDao.deleteOrder(oldOrd.orderId)
                        Log.d("DroploRepository", "Cleaned duplicate temporary order: ${oldOrd.orderId}")
                    }
                }
            } catch (e: Exception) {
                Log.w("DroploRepository", "Deduplication error: ${e.message}")
            }

            Result.success(finalOrder)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus, customLogMessage: String? = null) = withContext(Dispatchers.IO) {
        val existing = orderDao.getOrderByIdDirect(orderId) ?: return@withContext
        val timeFormat = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
        val currentTime = timeFormat.format(Date())

        val updatedLogs = existing.trackingLogs.toMutableList()
        val logDesc = customLogMessage ?: when (newStatus) {
            OrderStatus.PENDING -> "Order placed and waiting for fulfillment processing"
            OrderStatus.ON_HOLD -> "Order has been placed on hold for review (সাময়িক স্থগিত)"
            OrderStatus.PENDING_PAYMENT -> "Order awaiting payment confirmation (পেমেন্ট অপেক্ষারত)"
            OrderStatus.SCHEDULE_DELIVERY -> "Delivery scheduled for designated date (ডেলিভারি শিডিউল)"
            OrderStatus.PROCESSING -> "Order transferred to fulfillment partner & packaging in progress (প্রসেসিং ও প্যাকেজিং চলছে)"
            OrderStatus.SHIPPED -> "Parcel handed over to courier rider for dispatch (কুরিয়ারে হস্তান্তর)"
            OrderStatus.DELIVERED -> "Parcel successfully delivered to customer (ডেলিভারি সম্পন্ন / Complete)"
            OrderStatus.CANCELLED -> "অর্ডারটি বাতিল করা হয়েছে (Cancelled by Admin)"
            OrderStatus.RETURN_REQUESTED -> "Return / Exchange request initiated for this parcel"
        }

        updatedLogs.add(
            SteadfastTrackingLog(
                status = when (newStatus) {
                    OrderStatus.CANCELLED -> "Order Cancelled (বাতিল)"
                    OrderStatus.ON_HOLD -> "On Hold (সাময়িক স্থগিত)"
                    OrderStatus.PENDING_PAYMENT -> "Pending Payment (পেমেন্ট অপেক্ষারত)"
                    OrderStatus.SCHEDULE_DELIVERY -> "Schedule Delivery (ডেলিভারি শিডিউল)"
                    OrderStatus.PROCESSING -> "Processing & Packaging (প্রসেসিং চলছে)"
                    OrderStatus.SHIPPED -> "Shipped & Out for Delivery (কুরিয়ারে হস্তান্তর)"
                    OrderStatus.DELIVERED -> "Delivered / Complete (সম্পন্ন)"
                    OrderStatus.PENDING -> "Pending (অপেক্ষারত)"
                    OrderStatus.RETURN_REQUESTED -> "Return Requested"
                },
                description = logDesc,
                timestamp = currentTime,
                hubLocation = if (newStatus == OrderStatus.DELIVERED) "Customer Address" else "DroploMart Logistics Hub",
                isCompleted = true
            )
        )

        val updated = existing.copy(
            orderStatus = newStatus,
            trackingLogs = updatedLogs
        )
        orderDao.updateOrder(updated)
    }

    /**
     * Syncs order status with live server
     */
    suspend fun syncOrderLiveStatus(orderId: String): Result<Order> = withContext(Dispatchers.IO) {
        try {
            val existing = orderDao.getOrderByIdDirect(orderId)
                ?: return@withContext Result.failure(Exception("Order $orderId not found locally"))

            val liveResult = DroploApiClient.fetchLiveOrderStatus(orderId, existing.customerPhone)
            if (liveResult.isSuccess) {
                val data = liveResult.getOrNull()

                // If the order was deleted or not found on the server, mark as CANCELLED via updateOrderStatus
                if (data?.notFoundOnServer == true) {
                    val cancelMessage = "এই অর্ডারটি Admin দ্বারা মুছে ফেলা হয়েছে বা বাতিল করা হয়েছে"
                    if (existing.orderStatus != OrderStatus.CANCELLED) {
                        updateOrderStatus(
                            orderId = orderId,
                            newStatus = OrderStatus.CANCELLED,
                            customLogMessage = cancelMessage
                        )
                        val refreshed = orderDao.getOrderByIdDirect(orderId)
                            ?: existing.copy(orderStatus = OrderStatus.CANCELLED)
                        Log.d("DroploRepository", "Order $orderId marked CANCELLED because it was deleted on server (notFoundOnServer=true)")
                        return@withContext Result.success(refreshed)
                    } else {
                        return@withContext Result.success(existing)
                    }
                }

                var hasChanges = false
                var current = existing

                if (data?.orderStatus != null && data.orderStatus != existing.orderStatus) {
                    val timeFormat = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
                    val currentTime = timeFormat.format(Date())
                    val updatedLogs = current.trackingLogs.toMutableList()
                    val statusText = when (data.orderStatus) {
                        OrderStatus.CANCELLED -> "Order Cancelled (অর্ডার বাতিল)"
                        OrderStatus.ON_HOLD -> "On Hold (সাময়িক স্থগিত)"
                        OrderStatus.PENDING_PAYMENT -> "Pending Payment (পেমেন্ট অপেক্ষারত)"
                        OrderStatus.SCHEDULE_DELIVERY -> "Schedule Delivery (ডেলিভারি শিডিউল)"
                        OrderStatus.PROCESSING -> "Processing & Packaging (প্রসেসিং চলছে)"
                        OrderStatus.SHIPPED -> "Shipped & Out for Delivery (কুরিয়ারে হস্তান্তর)"
                        OrderStatus.DELIVERED -> "Delivered / Complete (ডেলিভারি সম্পন্ন)"
                        OrderStatus.PENDING -> "Pending (অপেক্ষারত)"
                        OrderStatus.RETURN_REQUESTED -> "Return Requested"
                    }
                    updatedLogs.add(
                        SteadfastTrackingLog(
                            status = statusText,
                            description = data.statusMessage ?: "Status updated from DroploMart admin server",
                            timestamp = currentTime,
                            hubLocation = "DroploMart Live Sync",
                            isCompleted = true
                        )
                    )
                    current = current.copy(
                        orderStatus = data.orderStatus,
                        trackingLogs = updatedLogs
                    )
                    hasChanges = true
                }

                if (!data?.consignmentId.isNullOrBlank() && data?.consignmentId != existing.steadfastConsignmentId) {
                    current = current.copy(
                        steadfastConsignmentId = data!!.consignmentId!!,
                        courierName = data.courierName ?: "DroploMart Delivery",
                        steadfastTrackingCode = if (data.consignmentId.isNotBlank()) "https://droplomart.com.bd/track" else ""
                    )
                    hasChanges = true
                }

                if (hasChanges) {
                    orderDao.updateOrder(current)
                    Log.d("DroploRepository", "Order $orderId synchronized with live status: ${current.orderStatus}")
                }
                return@withContext Result.success(current)
            }

            Result.success(existing)
        } catch (e: Exception) {
            Log.e("DroploRepository", "Error syncing order $orderId", e)
            Result.failure(e)
        }
    }

    /**
     * Syncs all placed orders
     */
    suspend fun syncAllOrdersLiveStatus(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val orders = orderDao.getAllOrdersDirect()
            var syncCount = 0
            for (ord in orders) {
                syncOrderLiveStatus(ord.orderId)
                syncCount++
            }
            Result.success(syncCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelCustomerOrder(orderId: String, reason: String = "Cancelled by user") = withContext(Dispatchers.IO) {
        updateOrderStatus(orderId, OrderStatus.CANCELLED, "অর্ডারটি বাতিল করা হয়েছে ($reason)")
    }

    suspend fun deleteOrder(orderId: String) = withContext(Dispatchers.IO) {
        context?.let { DeviceStorage.removePlacedOrder(it, orderId) }
        orderDao.deleteOrder(orderId)
    }

    // User Profile
    fun updateUserProfile(name: String, phone: String, email: String, address: String) {
        _userProfile.value = _userProfile.value.copy(
            fullName = name,
            phone = phone,
            email = email,
            defaultAddress = address
        )
    }

    // OTP Verification
    suspend fun sendOtp(phone: String): Result<DroploApiClient.OtpResult> = withContext(Dispatchers.IO) {
        DroploApiClient.sendOtp(phone)
    }

    suspend fun verifyOtp(phone: String, otp: String): Result<DroploApiClient.OtpResult> = withContext(Dispatchers.IO) {
        DroploApiClient.verifyOtp(phone, otp)
    }

    fun toggleAdminMode() {
        _userProfile.value = _userProfile.value.copy(isAdmin = !_userProfile.value.isAdmin)
    }
}
