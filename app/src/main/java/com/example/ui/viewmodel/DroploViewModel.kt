package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DeviceStorage
import com.example.data.local.DroploDatabase
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.DeliveryZone
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.ProductQA
import com.example.data.model.ProductReview
import com.example.data.model.UserProfile
import com.example.data.model.WishlistItem
import com.example.data.remote.DroploApiClient
import com.example.data.repository.DroploRepository
import com.example.data.repository.SeedData
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOption(val title: String) {
    POPULAR("Popularity (জনপ্রিয়)"),
    PRICE_LOW_TO_HIGH("Price: Low to High (কম থেকে বেশি দাম)"),
    PRICE_HIGH_TO_LOW("Price: High to Low (বেশি থেকে কম দাম)"),
    NEWEST("Newest First (নতুন কালেকশন)")
}

data class FilterState(
    val category: String? = null,
    val brand: String? = null,
    val minPrice: Double = 0.0,
    val maxPrice: Double = 100000.0,
    val inStockOnly: Boolean = false,
    val sortOption: SortOption = SortOption.POPULAR,
    val isGridView: Boolean = true
)

class DroploViewModel(application: Application) : AndroidViewModel(application) {

    private val database = DroploDatabase.getDatabase(application)
    val repository = DroploRepository(database, application)

    // Unique random device_id generated on first app launch and persisted in local storage
    val deviceId: String = DeviceStorage.getOrCreateDeviceId(application)

    // OTP Verification State
    private val _isSendingOtp = MutableStateFlow(false)
    val isSendingOtp = _isSendingOtp.asStateFlow()

    private val _isVerifyingOtp = MutableStateFlow(false)
    val isVerifyingOtp = _isVerifyingOtp.asStateFlow()

    private val _isOtpVerified = MutableStateFlow(false)
    val isOtpVerified = _isOtpVerified.asStateFlow()

    private val _verifiedPhone = MutableStateFlow("")
    val verifiedPhone = _verifiedPhone.asStateFlow()

    private val _otpStatusMessage = MutableStateFlow<String?>(null)
    val otpStatusMessage = _otpStatusMessage.asStateFlow()

    private val _otpIsError = MutableStateFlow(false)
    val otpIsError = _otpIsError.asStateFlow()

    // Events (Snackbar messages)
    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    // Language Toggle (false = English, true = Bangla)
    private val _isBangla = MutableStateFlow(false)
    val isBangla = _isBangla.asStateFlow()

    // Support Chat State
    private val _isSupportChatOpen = MutableStateFlow(false)
    val isSupportChatOpen = _isSupportChatOpen.asStateFlow()

    private val _supportChatProductId = MutableStateFlow<Long?>(null)
    val supportChatProductId = _supportChatProductId.asStateFlow()

    // ১. প্রতিটা response আসার পর, যদি product_id null না হয়, সেটা lastProductId-তে সেভ করা হবে
    private var lastProductId: Long? = null

    private val _isAssistantThinking = MutableStateFlow(false)
    val isAssistantThinking = _isAssistantThinking.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            "Droplomart Support: আসসালামু আলাইকুম! Droplomart Live AI Support-এ আপনাকে স্বাগতম। পণ্য, স্টক, ডেলিভারি বা যেকোনো তথ্যের জন্য এখানে জিজ্ঞেস করুন।",
            "Droplomart Support: আপনি চ্যাট থেকেই যেকোনো পণ্য সরাসরি অর্ডার করতে পারেন! পণ্যের নাম ও পরিমাণ লিখে জানান।"
        )
    )
    val chatMessages = _chatMessages.asStateFlow()

    // AI Chat Conversational Order Flow State
    private val _chatOrderFlowState = MutableStateFlow(ChatOrderFlowState.NONE)
    val chatOrderFlowState = _chatOrderFlowState.asStateFlow()

    private val _chatOrderDraft = MutableStateFlow(ChatOrderDraft())
    val chatOrderDraft = _chatOrderDraft.asStateFlow()

    private val _chatSuggestedReplies = MutableStateFlow<List<String>>(
        listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "ডেলিভারি চার্জ কত?", "bKash পেমেন্ট কিভাবে করবো?", "অর্ডার ট্র্যাকিং")
    )
    val chatSuggestedReplies = _chatSuggestedReplies.asStateFlow()

    // User Profile
    val userProfile: StateFlow<UserProfile> = repository.userProfile

    // Dynamic Categories & Sliders from Laravel API
    val categories: StateFlow<List<com.example.data.model.CategoryItem>> = repository.categories
    val heroBanners: StateFlow<List<com.example.data.model.HeroBannerItem>> = repository.heroBanners

    // Products Flow
    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val featuredProducts: StateFlow<List<Product>> = repository.featuredProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bestSellerProducts: StateFlow<List<Product>> = repository.bestSellerProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val flashDeals: StateFlow<List<Product>> = repository.flashDeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart & Wishlist
    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistItems: StateFlow<List<WishlistItem>> = repository.wishlistItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCartCount: StateFlow<Int> = repository.totalCartCount
        .combine(cartItems) { count, items ->
            count ?: items.sumOf { it.quantity }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Orders
    val allOrders: StateFlow<List<Order>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCoupons: StateFlow<List<Coupon>> = repository.activeCoupons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search & Filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    val filterState = _filterState.asStateFlow()

    val filteredProducts: StateFlow<List<Product>> = combine(
        allProducts,
        _searchQuery,
        _filterState
    ) { products, query, filter ->
        var list = products

        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            list = list.filter {
                it.title.lowercase().contains(q) ||
                        it.titleBn.lowercase().contains(q) ||
                        it.brand.lowercase().contains(q) ||
                        it.category.lowercase().contains(q) ||
                        it.description.lowercase().contains(q)
            }
        }

        if (filter.category != null) {
            val selectedCat = filter.category.trim().lowercase()
            list = list.filter { prod ->
                val prodCat = prod.category.trim().lowercase()
                val prodSub = prod.subCategory.trim().lowercase()
                val prodTitle = prod.title.trim().lowercase()

                prodCat == selectedCat ||
                        prodCat.contains(selectedCat) ||
                        selectedCat.contains(prodCat) ||
                        prodSub.contains(selectedCat) ||
                        selectedCat.contains(prodSub) ||
                        (selectedCat.contains("beauty") && (prodCat.contains("beauty") || prodCat.contains("grooming") || prodCat.contains("health") || prodTitle.contains("trimmer") || prodTitle.contains("facial") || prodTitle.contains("brush"))) ||
                        (selectedCat.contains("kitchen") && (prodCat.contains("kitchen") || prodSub.contains("kitchen") || prodTitle.contains("grinding") || prodTitle.contains("hanger") || prodTitle.contains("chopper") || prodTitle.contains("door"))) ||
                        (selectedCat.contains("gadget") && (prodCat.contains("gadget") || prodCat.contains("accessories") || prodCat.contains("speaker") || prodCat.contains("neckband"))) ||
                        (selectedCat.contains("watch") && (prodCat.contains("watch") || prodTitle.contains("watch"))) ||
                        (selectedCat.contains("audio") && (prodCat.contains("audio") || prodSub.contains("audio") || prodCat.contains("earphone") || prodCat.contains("headphone") || prodTitle.contains("headphone") || prodTitle.contains("neckband") || prodTitle.contains("speaker"))) ||
                        (selectedCat.contains("gaming") && (prodCat.contains("gaming") || prodTitle.contains("gaming") || prodTitle.contains("keyboard") || prodTitle.contains("mouse"))) ||
                        (selectedCat.contains("power") && (prodCat.contains("power") || prodCat.contains("electronic") || prodTitle.contains("power bank") || prodTitle.contains("charger"))) ||
                        (selectedCat.contains("electronic") && (prodCat.contains("electronic") || prodCat.contains("power") || prodTitle.contains("power bank")))
            }
        }

        if (filter.brand != null) {
            list = list.filter { it.brand.equals(filter.brand, ignoreCase = true) }
        }

        list = list.filter { it.discountPrice in filter.minPrice..filter.maxPrice }

        if (filter.inStockOnly) {
            list = list.filter { it.stockCount > 0 }
        }

        when (filter.sortOption) {
            SortOption.POPULAR -> list.sortedByDescending { it.rating * it.reviewCount }
            SortOption.PRICE_LOW_TO_HIGH -> list.sortedBy { it.discountPrice }
            SortOption.PRICE_HIGH_TO_LOW -> list.sortedByDescending { it.discountPrice }
            SortOption.NEWEST -> list.sortedByDescending { it.id }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Checkout State
    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon = _appliedCoupon.asStateFlow()

    private val _couponInput = MutableStateFlow("")
    val couponInput = _couponInput.asStateFlow()

    private val _selectedDeliveryZone = MutableStateFlow(DeliveryZone.INSIDE_DHAKA)
    val selectedDeliveryZone = _selectedDeliveryZone.asStateFlow()

    private val _selectedPaymentMethod = MutableStateFlow(PaymentMethod.CASH_ON_DELIVERY)
    val selectedPaymentMethod = _selectedPaymentMethod.asStateFlow()

    private val _placedOrder = MutableStateFlow<Order?>(null)
    val placedOrder = _placedOrder.asStateFlow()

    private val _isPlacingOrder = MutableStateFlow(false)
    val isPlacingOrder = _isPlacingOrder.asStateFlow()

    // REST API Sync State
    val apiSyncStatus: StateFlow<String> = repository.apiSyncStatus

    private val _isFetchingApi = MutableStateFlow(false)
    val isFetchingApi = _isFetchingApi.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    // Tracking Order Selection
    private val _selectedOrderForTracking = MutableStateFlow<Order?>(null)
    val selectedOrderForTracking = _selectedOrderForTracking.asStateFlow()

    init {
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }
    }

    fun refreshAllData(showToast: Boolean = false) {
        viewModelScope.launch {
            _isRefreshing.value = true
            _isFetchingApi.value = true
            try {
                val result = repository.fetchAndSyncAllData()
                result.onSuccess { list ->
                    Log.i("DroploViewModel", "Pull to refresh successfully synced ${list.size} products, categories, counts, and banners")
                    if (showToast) {
                        _userMessage.emit("Updated ${list.size} products and categories from droplomart.com")
                    }
                }.onFailure { error ->
                    Log.w("DroploViewModel", "Pull to refresh notice: ${error.message}")
                }
            } catch (e: Exception) {
                Log.e("DroploViewModel", "Exception during pull-to-refresh", e)
            } finally {
                _isRefreshing.value = false
                _isFetchingApi.value = false
            }
        }
    }

    fun fetchProductsFromApi(showToast: Boolean = false) {
        refreshAllData(showToast)
    }

    fun toggleLanguage() {
        _isBangla.value = !_isBangla.value
    }

    fun openSupportChat(open: Boolean, productId: Long? = null) {
        _isSupportChatOpen.value = open
        if (open) {
            if (productId != null) {
                lastProductId = productId
                _supportChatProductId.value = productId
            }
            if (_chatOrderFlowState.value == ChatOrderFlowState.NONE) {
                val currentProduct = allProducts.value.find { it.id == (_supportChatProductId.value ?: lastProductId) }
                if (currentProduct != null) {
                    _chatSuggestedReplies.value = listOf(
                        "🛒 এই পণ্যটি অর্ডার করতে চাই",
                        "পণ্যের বিবরণ ও দাম কত?",
                        "ডেলিভারি চার্জ কত?"
                    )
                } else {
                    _chatSuggestedReplies.value = listOf(
                        "🛒 প্রোডাক্ট অর্ডার করতে চাই",
                        "ডেলিভারি চার্জ কত?",
                        "bKash পেমেন্ট কিভাবে করবো?",
                        "অর্ডার ট্র্যাকিং"
                    )
                }
            }
        }
    }

    fun addChatMessage(sender: String, text: String) {
        val prefix = if (sender == "user") "You: " else "Droplomart Support: "
        val formatted = if (text.startsWith("You:") || text.startsWith("Droplomart Support:")) {
            text
        } else {
            "$prefix$text"
        }
        _chatMessages.value = _chatMessages.value + formatted
    }

    fun sendMessageToAssistant(userMessage: String, productId: Long? = null) {
        if (userMessage.isBlank()) return
        // ইউজারের নিজের মেসেজটা সাথে সাথে চ্যাট লিস্টে যোগ করো (ডানপাশে/নিজের bubble হিসেবে)
        addChatMessage(sender = "user", text = userMessage)

        val isCancelling = ChatOrderManager.isCancelIntent(userMessage)
        val isStartingNew = ChatOrderManager.isStartNewOrderIntent(userMessage)
        if (isCancelling) {
            lastProductId = null
            _supportChatProductId.value = null
            _chatOrderFlowState.value = ChatOrderFlowState.NONE
            _chatOrderDraft.value = ChatOrderDraft()
        } else if (isStartingNew) {
            lastProductId = null
            _supportChatProductId.value = null
        }

        val targetProductId = if (isCancelling || isStartingNew) null else (productId ?: lastProductId ?: _supportChatProductId.value)

        // conversational order manager এর মাধ্যমে মেসেজ প্রসেস করা
        val stepResult = ChatOrderManager.processMessage(
            userMessage = userMessage,
            currentState = _chatOrderFlowState.value,
            currentDraft = _chatOrderDraft.value,
            allProducts = allProducts.value,
            userProfile = userProfile.value,
            activeProductId = targetProductId
        )

        _chatOrderFlowState.value = stepResult.newFlowState
        _chatOrderDraft.value = stepResult.newDraft
        _chatSuggestedReplies.value = stepResult.newSuggestedReplies

        if (stepResult.newFlowState == ChatOrderFlowState.NONE && stepResult.newDraft.product == null) {
            lastProductId = null
            _supportChatProductId.value = null
        }

        if (stepResult.botResponse != null) {
            addChatMessage(sender = "support", text = stepResult.botResponse)
        }

        // ১ & ২: চ্যাটে OTP পাঠানোর নির্দেশ থাকলে sendOtp কল করে OTP পাঠানো (একই OTP লজিক রিইউজ)
        if (stepResult.shouldSendOtp) {
            val phone = stepResult.otpPhoneToSend ?: _chatOrderDraft.value.customerPhone.ifBlank { userProfile.value.phone }
            val cleanPhone = phone.trim().replace("+88", "").replace(" ", "").replace("-", "")

            _isAssistantThinking.value = true
            sendOtp(cleanPhone) { sendResult ->
                _isAssistantThinking.value = false
                sendResult.onSuccess { res ->
                    val msg = buildString {
                        appendLine("📲 আপনার মোবাইল নম্বর **$cleanPhone**-এ একটি **৬-সংখ্যার গোপন OTP কোড** পাঠানো হয়েছে।")
                        appendLine()
                        appendLine("অর্ডার কনফার্ম করতে অনুগ্রহ করে এসএমএস-এ আসা **৬-ডিজিট কোডটি** চ্যাটে লিখে পাঠান (যেমন: 123456)।")
                        appendLine("*(কোড না পেলে 'OTP আবার পাঠান' লিখুন অথবা বাতিল করতে 'বাতিল' লিখুন)*")
                    }
                    addChatMessage(sender = "support", text = msg.trim())
                    _chatSuggestedReplies.value = listOf("OTP আবার পাঠান", "বাতিল করুন")
                    _chatOrderFlowState.value = ChatOrderFlowState.AWAITING_OTP
                }.onFailure { err ->
                    val errMsg = buildString {
                        appendLine("❌ OTP পাঠাতে সমস্যা হয়েছে: ${err.message ?: "সার্ভার রেসপন্স দেয়নি"}")
                        appendLine()
                        appendLine("দয়া করে আপনার নম্বরটি ($cleanPhone) সঠিক কিনা পরীক্ষা করুন অথবা 'OTP আবার পাঠান' লিখুন।")
                    }
                    addChatMessage(sender = "support", text = errMsg.trim())
                    _chatSuggestedReplies.value = listOf("OTP আবার পাঠান", "বাতিল করুন")
                    _chatOrderFlowState.value = ChatOrderFlowState.AWAITING_OTP
                }
            }
            return
        }

        // ৩, ৪, ৫: চ্যাটে OTP কোড প্রদান করলে verifyOtp কল করে ভেরিফাই করা এবং সফল হলেই কেবল placeOrder (with device_id) কল করা
        if (stepResult.otpCodeToVerify != null) {
            val draft = _chatOrderDraft.value
            val phone = draft.customerPhone.ifBlank { userProfile.value.phone }
            val cleanPhone = phone.trim().replace("+88", "").replace(" ", "").replace("-", "")
            val cleanOtp = stepResult.otpCodeToVerify.trim()

            _isAssistantThinking.value = true
            verifyOtp(cleanPhone, cleanOtp) { verifyResult ->
                _isAssistantThinking.value = false
                verifyResult.onSuccess { res ->
                    addChatMessage(
                        sender = "support",
                        text = "✅ আপনার মোবাইল নম্বর ($cleanPhone) সফলভাবে যাচাই সম্পন্ন হয়েছে!\n\n⏳ এখন DroploMart সার্ভারে আপনার অর্ডারটি বুকিং দেওয়া হচ্ছে..."
                    )

                    val orderedProduct = draft.product
                    if (orderedProduct != null) {
                        val orderItem = CartItem(
                            productId = orderedProduct.id,
                            productTitle = orderedProduct.title,
                            brand = orderedProduct.brand,
                            imageUrl = orderedProduct.imageUrls.firstOrNull() ?: "",
                            price = orderedProduct.discountPrice,
                            originalPrice = orderedProduct.basePrice,
                            quantity = draft.quantity
                        )

                        _isAssistantThinking.value = true
                        _chatOrderFlowState.value = ChatOrderFlowState.SUBMITTING_ORDER
                        placeOrder(
                            name = draft.customerName,
                            phone = cleanPhone,
                            email = userProfile.value.email.ifBlank { "customer@droplomart.com" },
                            address = draft.deliveryAddress,
                            city = draft.city,
                            transactionId = "",
                            notes = "Ordered via DroploMart AI Live Support Chat (OTP Verified)",
                            customItems = listOf(orderItem),
                            zone = draft.deliveryZone,
                            onFailure = { error ->
                                _isAssistantThinking.value = false
                                _chatOrderFlowState.value = ChatOrderFlowState.ORDER_FAILED
                                _chatSuggestedReplies.value = listOf("পুনরায় চেষ্টা করুন", "বাতিল করুন")
                                val errMsg = "❌ দুঃখিত, অর্ডার সাবমিট করতে সমস্যা হয়েছে: ${error.message ?: "সার্ভার রেসপন্স দেয়নি"}\n\nআপনি কি আবার চেষ্টা করতে চান? 'পুনরায় চেষ্টা করুন' অথবা 'বাতিল করুন' লিখে জানান।"
                                addChatMessage(sender = "support", text = errMsg)
                            },
                            onSuccess = { order ->
                                _isAssistantThinking.value = false
                                _chatOrderFlowState.value = ChatOrderFlowState.NONE
                                _chatOrderDraft.value = ChatOrderDraft()
                                _chatSuggestedReplies.value = listOf("🛒 নতুন অর্ডার করুন", "অর্ডার ট্র্যাকিং", "সাহায্য চাই")

                                val successMsg = buildString {
                                    appendLine("🎉 **আপনার অর্ডার সফলভাবে সম্পন্ন হয়েছে!**")
                                    appendLine()
                                    appendLine("🔖 অর্ডার আইডি: **${order.orderId}**")
                                    appendLine("📦 পণ্য: **${orderedProduct.title} (${draft.quantity} টি)**")
                                    appendLine("💰 সর্বমোট প্রদেয়: **৳${order.totalAmount.toInt()}** (ক্যাশ অন ডেলিভারি)")
                                    appendLine("📍 ডেলিভারি ঠিকানা: **${order.deliveryAddress}**")
                                    appendLine()
                                    appendLine("আমাদের কাস্টমার প্রতিনিধি শীঘ্রই আপনার সাথে (${order.customerPhone}) যোগাযোগ করে অর্ডারটি কনফার্ম করবেন এবং Steadfast কুরিয়ারে বুকিং দেওয়া হবে।")
                                    appendLine("Orders স্ক্রিনে গিয়ে আপনি যেকোনো সময় আপনার অর্ডারের লাইভ ট্র্যাকিং দেখতে পারেন। ❤️")
                                }
                                addChatMessage(sender = "support", text = successMsg)
                            }
                        )
                    } else {
                        _chatOrderFlowState.value = ChatOrderFlowState.NONE
                        addChatMessage(sender = "support", text = "⚠️ অর্ডারের পণ্য খুঁজে পাওয়া যায়নি। অনুগ্রহ করে নতুন করে চেষ্টা করুন।")
                    }
                }.onFailure { err ->
                    _chatOrderFlowState.value = ChatOrderFlowState.AWAITING_OTP
                    _chatSuggestedReplies.value = listOf("OTP আবার পাঠান", "বাতিল করুন")

                    val failMsg = "❌ ভুল OTP কোড অথবা মেয়াদ শেষ হয়ে গেছে (${err.message ?: "যাচাই ব্যর্থ"})\n\nদয়া করে সঠিক ৬-সংখ্যার OTP কোডটি লিখুন অথবা নতুন কোড পেতে 'OTP আবার পাঠান' লিখুন।"
                    addChatMessage(sender = "support", text = failMsg)
                }
            }
            return
        }

        if (!stepResult.shouldPassToBackendAssistant) {
            return
        }

        viewModelScope.launch {
            _isAssistantThinking.value = true
            val result = repository.apiClient.askAssistant(userMessage, targetProductId)
            _isAssistantThinking.value = false
            result.onSuccess { response ->
                // ১. প্রতিটা response আসার পর, যদি product_id null না হয়, সেটা lastProductId-তে সেভ করে রাখো
                if (response.productId != null) {
                    lastProductId = response.productId
                    _supportChatProductId.value = response.productId
                }
                addChatMessage(sender = "support", text = response.answer)
            }.onFailure { error ->
                val fallback = error.message?.takeIf { it.isNotBlank() && it.contains("সময়") }
                    ?: "দুঃখিত, এই মুহূর্তে উত্তর দেওয়া যাচ্ছে না। WhatsApp-এ যোগাযোগ করুন।"
                addChatMessage(
                    sender = "support",
                    text = fallback
                )
            }
        }
    }

    fun sendChatMessage(text: String) {
        sendMessageToAssistant(text)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String?) {
        _filterState.value = _filterState.value.copy(category = category)
    }

    fun setBrandFilter(brand: String?) {
        _filterState.value = _filterState.value.copy(brand = brand)
    }

    fun setPriceRange(min: Double, max: Double) {
        _filterState.value = _filterState.value.copy(minPrice = min, maxPrice = max)
    }

    fun setSortOption(sort: SortOption) {
        _filterState.value = _filterState.value.copy(sortOption = sort)
    }

    fun toggleGridView() {
        _filterState.value = _filterState.value.copy(isGridView = !_filterState.value.isGridView)
    }

    fun resetFilters() {
        _filterState.value = FilterState()
        _searchQuery.value = ""
    }

    // Cart Actions
    fun addToCart(product: Product, size: String = "", color: String = "", qty: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product, size, color, qty)
            _userMessage.emit("Added ${product.title.take(24)}... to cart!")
        }
    }

    fun updateCartQuantity(item: CartItem, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(item, newQty)
        }
    }

    fun removeCartItem(item: CartItem) {
        viewModelScope.launch {
            repository.removeCartItem(item)
            _userMessage.emit("Item removed from cart")
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    // Wishlist Actions
    fun toggleWishlist(product: Product) {
        viewModelScope.launch {
            repository.toggleWishlist(product)
            _userMessage.emit("Wishlist updated for ${product.title.take(20)}...")
        }
    }

    // Coupon Actions
    fun setCouponInput(code: String) {
        _couponInput.value = code
    }

    fun applyCoupon() {
        val code = _couponInput.value.trim()
        if (code.isBlank()) return

        val currentCart = cartItems.value
        val subtotal = currentCart.sumOf { it.price * it.quantity }

        viewModelScope.launch {
            val result = repository.validateCoupon(code, subtotal)
            result.onSuccess { coupon ->
                _appliedCoupon.value = coupon
                _userMessage.emit("🎉 Coupon ${coupon.code} applied successfully! (${coupon.title})")
            }.onFailure { error ->
                _userMessage.emit("❌ ${error.message}")
            }
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
        _couponInput.value = ""
    }

    // Delivery Zone & Payment Method
    fun setDeliveryZone(zone: DeliveryZone) {
        _selectedDeliveryZone.value = zone
    }

    fun setPaymentMethod(method: PaymentMethod) {
        _selectedPaymentMethod.value = method
    }

    fun setSelectedOrderForTracking(order: Order?) {
        _selectedOrderForTracking.value = order
    }

    // Place Order
    fun placeOrder(
        name: String,
        phone: String,
        email: String,
        address: String,
        city: String,
        transactionId: String = "",
        notes: String = "",
        customItems: List<CartItem>? = null,
        zone: DeliveryZone? = null,
        onFailure: (Throwable) -> Unit = {},
        onSuccess: (Order) -> Unit = {}
    ) {
        val items = customItems ?: cartItems.value
        if (items.isEmpty()) {
            viewModelScope.launch { _userMessage.emit("Your cart is empty!") }
            onFailure(Exception("Your cart is empty!"))
            return
        }

        if (name.isBlank() || phone.isBlank() || address.isBlank()) {
            viewModelScope.launch { _userMessage.emit("Please fill in your name, phone number, and delivery address.") }
            onFailure(Exception("Please fill in your name, phone number, and delivery address."))
            return
        }

        val cleanPhone = phone.trim().replace("+88", "").replace(" ", "").replace("-", "")
        if (!_isOtpVerified.value || _verifiedPhone.value != cleanPhone) {
            val errorMsg = "অর্ডার সম্পন্ন করার জন্য মোবাইল নম্বর ($cleanPhone) OTP দিয়ে যাচাই করা বাধ্যতামূলক।"
            viewModelScope.launch { _userMessage.emit("❌ $errorMsg") }
            onFailure(IllegalStateException(errorMsg))
            return
        }

        _isPlacingOrder.value = true
        viewModelScope.launch {
            val targetZone = zone ?: _selectedDeliveryZone.value
            val result = repository.placeOrder(
                customerName = name,
                customerPhone = phone,
                customerEmail = email,
                deliveryAddress = address,
                cityDivision = city,
                deliveryZone = targetZone,
                items = items,
                appliedCoupon = _appliedCoupon.value,
                paymentMethod = _selectedPaymentMethod.value,
                transactionId = transactionId,
                notes = notes,
                deviceId = deviceId
            )
            _isPlacingOrder.value = false
            result.onSuccess { order ->
                _placedOrder.value = order
                _appliedCoupon.value = null
                _couponInput.value = ""
                resetOtpState()
                repository.updateUserProfile(name, phone, email, address)
                _userMessage.emit("🎉 Order ${order.orderId} placed successfully!")
                onSuccess(order)
            }.onFailure { error ->
                _userMessage.emit("Failed to place order: ${error.message}")
                onFailure(error)
            }
        }
    }

    // OTP Operations
    fun sendOtp(phone: String, onResult: ((Result<DroploApiClient.OtpResult>) -> Unit)? = null) {
        val cleanPhone = phone.trim().replace("+88", "").replace(" ", "").replace("-", "")
        if (cleanPhone.length < 10) {
            val err = Exception("অনুগ্রহ করে সঠিক মোবাইল নম্বর লিখুন")
            viewModelScope.launch {
                _otpIsError.value = true
                _otpStatusMessage.value = err.message
            }
            onResult?.invoke(Result.failure<DroploApiClient.OtpResult>(err))
            return
        }

        viewModelScope.launch {
            _isSendingOtp.value = true
            _otpStatusMessage.value = null
            _otpIsError.value = false
            val result = repository.sendOtp(cleanPhone)
            _isSendingOtp.value = false
            result.onSuccess { res ->
                _otpStatusMessage.value = res.message
                _otpIsError.value = false
                _userMessage.emit("✓ " + res.message)
            }.onFailure { err ->
                _otpStatusMessage.value = err.message ?: "OTP পাঠানো সম্ভব হয়নি"
                _otpIsError.value = true
                _userMessage.emit("❌ " + (_otpStatusMessage.value ?: "OTP Error"))
            }
            onResult?.invoke(result)
        }
    }

    fun verifyOtp(phone: String, otp: String, onResult: ((Result<DroploApiClient.OtpResult>) -> Unit)? = null) {
        val cleanPhone = phone.trim().replace("+88", "").replace(" ", "").replace("-", "")
        val cleanOtp = otp.trim()
        if (cleanOtp.length != 6) {
            val err = Exception("অনুগ্রহ করে ৬-ডিজিটের OTP কোড লিখুন")
            viewModelScope.launch {
                _otpIsError.value = true
                _otpStatusMessage.value = err.message
            }
            onResult?.invoke(Result.failure<DroploApiClient.OtpResult>(err))
            return
        }

        viewModelScope.launch {
            _isVerifyingOtp.value = true
            _otpStatusMessage.value = null
            _otpIsError.value = false
            val result = repository.verifyOtp(cleanPhone, cleanOtp)
            _isVerifyingOtp.value = false
            result.onSuccess { res ->
                _isOtpVerified.value = true
                _verifiedPhone.value = cleanPhone
                _otpStatusMessage.value = res.message
                _otpIsError.value = false
                _userMessage.emit("✓ " + res.message)
            }.onFailure { err ->
                _isOtpVerified.value = false
                _otpStatusMessage.value = err.message ?: "ভুল OTP বা যাচাই ব্যর্থ হয়েছে"
                _otpIsError.value = true
                _userMessage.emit("❌ " + (_otpStatusMessage.value ?: "Verification failed"))
            }
            onResult?.invoke(result)
        }
    }

    fun onPhoneChanged(newPhone: String) {
        val cleaned = newPhone.trim().replace("+88", "").replace(" ", "").replace("-", "")
        if (_isOtpVerified.value && cleaned != _verifiedPhone.value) {
            _isOtpVerified.value = false
            _otpStatusMessage.value = "ফোন নম্বর পরিবর্তিত হয়েছে। অনুগ্রহ করে পুনরায় OTP যাচাই করুন।"
            _otpIsError.value = false
        }
    }

    fun resetOtpState() {
        _isOtpVerified.value = false
        _verifiedPhone.value = ""
        _otpStatusMessage.value = null
        _otpIsError.value = false
    }

    // Reviews & QA
    fun submitReview(productId: Long, rating: Float, comment: String) {
        if (comment.isBlank()) return
        viewModelScope.launch {
            repository.addReview(productId, rating, comment)
            _userMessage.emit("Thank you! Your verified review has been submitted.")
        }
    }

    fun submitQuestion(productId: Long, question: String) {
        if (question.isBlank()) return
        viewModelScope.launch {
            repository.addQuestion(productId, question)
            _userMessage.emit("Question submitted! Droplomart team will answer shortly.")
        }
    }

    private val _isSyncingOrders = MutableStateFlow(false)
    val isSyncingOrders: StateFlow<Boolean> = _isSyncingOrders.asStateFlow()

    // Sync Live Order Status
    fun syncOrderLiveStatus(orderId: String, onDone: ((Order?) -> Unit)? = null) {
        _isSyncingOrders.value = true
        viewModelScope.launch {
            val result = repository.syncOrderLiveStatus(orderId)
            _isSyncingOrders.value = false
            result.onSuccess { updatedOrder ->
                onDone?.invoke(updatedOrder)
            }.onFailure {
                onDone?.invoke(null)
            }
        }
    }

    fun syncAllOrders() {
        _isSyncingOrders.value = true
        viewModelScope.launch {
            repository.syncAllOrdersLiveStatus()
            _isSyncingOrders.value = false
            // চুপচাপ sync হবে — কোনো message/popup আসবে না
        }
    }

    fun cancelCustomerOrder(orderId: String, reason: String = "Customer request") {
        viewModelScope.launch {
            repository.cancelCustomerOrder(orderId, reason)
            _userMessage.emit("❌ Order $orderId has been cancelled")
        }
    }

    fun deleteOrder(orderId: String) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
            _userMessage.emit("🗑️ Order $orderId has been deleted from history")
        }
    }

    // Admin Actions
    fun toggleAdminMode() {
        repository.toggleAdminMode()
        viewModelScope.launch {
            val mode = if (userProfile.value.isAdmin) "Admin Management Mode" else "Customer Store Mode"
            _userMessage.emit("Switched to $mode")
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus, customLog: String? = null) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus, customLog)
            _userMessage.emit("Order $orderId status updated to ${newStatus.name}")
        }
    }

    fun saveProduct(product: Product) {
        viewModelScope.launch {
            val id = repository.insertOrUpdateProduct(product)
            _userMessage.emit("Product saved successfully (ID: $id)")
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            _userMessage.emit("Product ${product.title.take(20)} deleted")
        }
    }

    fun updateUserProfile(name: String, phone: String, email: String, address: String) {
        repository.updateUserProfile(name, phone, email, address)
        viewModelScope.launch {
            _userMessage.emit("Profile details updated successfully")
        }
    }
}
