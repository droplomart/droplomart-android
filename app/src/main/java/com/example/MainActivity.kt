package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.ui.components.DroploTopBar
import com.example.ui.components.SupportChatDialog
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderSuccessScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.OrdersListScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileAndAdminScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.DroplomartTheme
import com.example.ui.viewmodel.DroploViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Catalog : Screen("catalog")
    object ProductDetail : Screen("product_detail")
    object Cart : Screen("cart")
    object Checkout : Screen("checkout")
    object OrderSuccess : Screen("order_success")
    object Orders : Screen("orders")
    object OrderTracking : Screen("order_tracking")
    object Wishlist : Screen("wishlist")
    object Profile : Screen("profile")
}

data class BottomNavItem(
    val title: String,
    val titleBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val screen: Screen,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    private val viewModel: DroploViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Coil ImageLoader with SSL & Droplomart OkHttpClient
        try {
            val imageLoader = coil.ImageLoader.Builder(applicationContext)
                .okHttpClient(com.example.data.remote.DroploApiClient.imageOkHttpClient)
                .crossfade(true)
                .build()
            coil.Coil.setImageLoader(imageLoader)
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Failed to init custom Coil ImageLoader", e)
        }

        // Initialize persistent unique device_id on first launch
        com.example.data.local.DeviceStorage.getOrCreateDeviceId(applicationContext)

        enableEdgeToEdge()
        setContent {
            DroplomartTheme {
                DroploApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DroploApp(viewModel: DroploViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var previousScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var activeOrderForTracking by remember { mutableStateOf<Order?>(null) }

    fun navigateTo(screen: Screen) {
        if (screen != currentScreen) {
            previousScreen = currentScreen
            currentScreen = screen
        }
    }

    // State collections
    val allProducts by viewModel.allProducts.collectAsState()
    val filteredProducts by viewModel.filteredProducts.collectAsState()
    val featuredProducts by viewModel.featuredProducts.collectAsState()
    val bestSellerProducts by viewModel.bestSellerProducts.collectAsState()
    val flashDeals by viewModel.flashDeals.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val wishlistItems by viewModel.wishlistItems.collectAsState()
    val totalCartCount by viewModel.totalCartCount.collectAsState()
    val allOrders by viewModel.allOrders.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val couponInput by viewModel.couponInput.collectAsState()
    val selectedDeliveryZone by viewModel.selectedDeliveryZone.collectAsState()
    val selectedPaymentMethod by viewModel.selectedPaymentMethod.collectAsState()
    val isPlacingOrder by viewModel.isPlacingOrder.collectAsState()
    val isFetchingApi by viewModel.isFetchingApi.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val isSyncingOrders by viewModel.isSyncingOrders.collectAsState()
    val apiSyncStatus by viewModel.apiSyncStatus.collectAsState()
    val isBangla by viewModel.isBangla.collectAsState()
    val isSupportChatOpen by viewModel.isSupportChatOpen.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val heroBanners by viewModel.heroBanners.collectAsState()

    // OTP Verification State
    val isOtpVerified by viewModel.isOtpVerified.collectAsState()
    val isSendingOtp by viewModel.isSendingOtp.collectAsState()
    val isVerifyingOtp by viewModel.isVerifyingOtp.collectAsState()
    val otpStatusMessage by viewModel.otpStatusMessage.collectAsState()
    val otpIsError by viewModel.otpIsError.collectAsState()

    val wishlistProductIds = remember(wishlistItems) { wishlistItems.map { it.productId }.toSet() }

    // Collect user snackbar notifications
    LaunchedEffect(Unit) {
        viewModel.userMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Handle back button smoothly
    BackHandler(enabled = currentScreen != Screen.Home) {
        when (currentScreen) {
            Screen.ProductDetail -> {
                currentScreen = if (previousScreen != Screen.ProductDetail && previousScreen != Screen.Checkout) previousScreen else Screen.Home
            }
            Screen.Checkout -> {
                currentScreen = if (previousScreen == Screen.ProductDetail) Screen.ProductDetail else Screen.Cart
            }
            Screen.OrderSuccess, Screen.OrderTracking -> {
                currentScreen = Screen.Orders
            }
            Screen.Cart, Screen.Catalog, Screen.Wishlist, Screen.Profile, Screen.Orders -> {
                currentScreen = Screen.Home
            }
            else -> {
                currentScreen = Screen.Home
            }
        }
    }

    val bottomNavItems = remember {
        listOf(
            BottomNavItem(
                title = "Home",
                titleBn = "হোম",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                screen = Screen.Home,
                testTag = "nav_home"
            ),
            BottomNavItem(
                title = "Store",
                titleBn = "পণ্যসমূহ",
                selectedIcon = Icons.Filled.GridView,
                unselectedIcon = Icons.Outlined.GridView,
                screen = Screen.Catalog,
                testTag = "nav_catalog"
            ),
            BottomNavItem(
                title = "Cart",
                titleBn = "কার্ট",
                selectedIcon = Icons.Filled.ShoppingCart,
                unselectedIcon = Icons.Outlined.ShoppingCart,
                screen = Screen.Cart,
                testTag = "nav_cart"
            ),
            BottomNavItem(
                title = "Orders",
                titleBn = "অর্ডার",
                selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
                unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                screen = Screen.Orders,
                testTag = "nav_orders"
            ),
            BottomNavItem(
                title = "Account",
                titleBn = "অ্যাকাউন্ট",
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                screen = Screen.Profile,
                testTag = "nav_profile"
            )
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (currentScreen in listOf(Screen.Home, Screen.Catalog)) {
                DroploTopBar(
                    searchQuery = searchQuery,
                    onSearchQueryChanged = { query ->
                        viewModel.setSearchQuery(query)
                        if (query.isNotEmpty() && currentScreen != Screen.Catalog) {
                            currentScreen = Screen.Catalog
                        }
                    },
                    cartCount = totalCartCount,
                    wishlistCount = wishlistItems.size,
                    isBangla = isBangla,
                    isFetchingApi = isFetchingApi,
                    onRefreshApi = { viewModel.fetchProductsFromApi(showToast = true) },
                    onCartClick = { currentScreen = Screen.Cart },
                    onWishlistClick = { currentScreen = Screen.Wishlist },
                    onSupportClick = { viewModel.openSupportChat(true) },
                    onToggleLanguage = { viewModel.toggleLanguage() }
                )
            }
        },
        bottomBar = {
            if (currentScreen in listOf(Screen.Home, Screen.Catalog, Screen.Cart, Screen.Orders, Screen.Profile, Screen.Wishlist)) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val isSelected = currentScreen == item.screen
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentScreen = item.screen },
                            icon = {
                                if (item.screen == Screen.Cart && totalCartCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = Color(0xFFFF6D00)) {
                                                Text("$totalCartCount", color = Color.White, fontSize = 9.sp)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.title,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.title,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = if (isBangla) item.titleBn else item.title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 10.sp
                                    )
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                Screen.Home -> {
                    HomeScreen(
                        allProducts = allProducts,
                        featuredProducts = featuredProducts,
                        bestSellerProducts = bestSellerProducts,
                        flashDeals = flashDeals,
                        categories = categories,
                        heroBanners = heroBanners,
                        wishlistProductIds = wishlistProductIds,
                        isBangla = isBangla,
                        isRefreshing = isRefreshing,
                        onRefresh = { viewModel.refreshAllData(showToast = false) },
                        onProductClick = { product ->
                            selectedProduct = product
                            navigateTo(Screen.ProductDetail)
                        },
                        onAddToCart = { product ->
                            viewModel.addToCart(product)
                        },
                        onToggleWishlist = { product ->
                            viewModel.toggleWishlist(product)
                        },
                        onCategoryClick = { catName ->
                            viewModel.setCategoryFilter(catName)
                            navigateTo(Screen.Catalog)
                        },
                        onViewAllClick = {
                            viewModel.resetFilters()
                            navigateTo(Screen.Catalog)
                        }
                    )
                }

                Screen.Catalog -> {
                    CatalogScreen(
                        products = filteredProducts,
                        filterState = filterState,
                        searchQuery = searchQuery,
                        wishlistProductIds = wishlistProductIds,
                        isBangla = isBangla,
                        categories = categories,
                        isRefreshing = isRefreshing,
                        onRefresh = { viewModel.refreshAllData(showToast = false) },
                        onProductClick = { product ->
                            selectedProduct = product
                            navigateTo(Screen.ProductDetail)
                        },
                        onAddToCart = { product ->
                            viewModel.addToCart(product)
                        },
                        onToggleWishlist = { product ->
                            viewModel.toggleWishlist(product)
                        },
                        onCategoryFilterChange = { viewModel.setCategoryFilter(it) },
                        onBrandFilterChange = { viewModel.setBrandFilter(it) },
                        onPriceRangeChange = { min, max -> viewModel.setPriceRange(min, max) },
                        onSortChange = { viewModel.setSortOption(it) },
                        onToggleGridView = { viewModel.toggleGridView() },
                        onResetFilters = { viewModel.resetFilters() }
                    )
                }

                Screen.ProductDetail -> {
                    val product = selectedProduct ?: allProducts.firstOrNull()
                    if (product != null) {
                        ProductDetailScreen(
                            product = product,
                            viewModel = viewModel,
                            isInWishlist = wishlistProductIds.contains(product.id),
                            onBackClick = {
                                currentScreen = if (previousScreen != Screen.ProductDetail && previousScreen != Screen.Checkout) previousScreen else Screen.Home
                            },
                            onBuyNowClick = { _, _, _, _ ->
                                navigateTo(Screen.Checkout)
                            },
                            onProductClick = { relProduct ->
                                selectedProduct = relProduct
                            }
                        )
                    }
                }

                Screen.Cart -> {
                    CartScreen(
                        cartItems = cartItems,
                        couponInput = couponInput,
                        appliedCoupon = appliedCoupon,
                        selectedDeliveryZone = selectedDeliveryZone,
                        isBangla = isBangla,
                        onCouponInputChange = { viewModel.setCouponInput(it) },
                        onApplyCoupon = { viewModel.applyCoupon() },
                        onRemoveCoupon = { viewModel.removeCoupon() },
                        onUpdateQuantity = { item, qty -> viewModel.updateCartQuantity(item, qty) },
                        onRemoveItem = { item -> viewModel.removeCartItem(item) },
                        onClearCart = { viewModel.clearCart() },
                        onDeliveryZoneChange = { viewModel.setDeliveryZone(it) },
                        onProceedToCheckout = { navigateTo(Screen.Checkout) },
                        onContinueShopping = { navigateTo(Screen.Catalog) }
                    )
                }

                Screen.Checkout -> {
                    CheckoutScreen(
                        userProfile = userProfile,
                        cartItems = cartItems,
                        appliedCoupon = appliedCoupon,
                        selectedDeliveryZone = selectedDeliveryZone,
                        selectedPaymentMethod = selectedPaymentMethod,
                        isPlacingOrder = isPlacingOrder,
                        isBangla = isBangla,
                        isOtpVerified = isOtpVerified,
                        isSendingOtp = isSendingOtp,
                        isVerifyingOtp = isVerifyingOtp,
                        otpStatusMessage = otpStatusMessage,
                        otpIsError = otpIsError,
                        onSendOtp = { viewModel.sendOtp(it) },
                        onVerifyOtp = { p, o -> viewModel.verifyOtp(p, o) },
                        onPhoneChanged = { viewModel.onPhoneChanged(it) },
                        onDeliveryZoneChange = { viewModel.setDeliveryZone(it) },
                        onPaymentMethodChange = { viewModel.setPaymentMethod(it) },
                        onPlaceOrder = { name, phone, email, address, city, trxId, notes ->
                            viewModel.placeOrder(name, phone, email, address, city, trxId, notes) { order ->
                                activeOrderForTracking = order
                                navigateTo(Screen.OrderSuccess)
                            }
                        },
                        onBackClick = {
                            currentScreen = if (previousScreen == Screen.ProductDetail) Screen.ProductDetail else Screen.Cart
                        }
                    )
                }

                Screen.OrderSuccess -> {
                    val order = activeOrderForTracking ?: allOrders.firstOrNull()
                    if (order != null) {
                        OrderSuccessScreen(
                            order = order,
                            onTrackOrder = { ord ->
                                activeOrderForTracking = ord
                                currentScreen = Screen.OrderTracking
                            },
                            onContinueShopping = { currentScreen = Screen.Home }
                        )
                    }
                }

                Screen.Orders -> {
                    OrdersListScreen(
                        orders = allOrders,
                        isBangla = isBangla,
                        isSyncing = isSyncingOrders,
                        onSyncAll = { viewModel.syncAllOrders() },
                        onOrderClick = { order ->
                            activeOrderForTracking = order
                            currentScreen = Screen.OrderTracking
                        },
                        onDeleteOrder = { orderId ->
                            viewModel.deleteOrder(orderId)
                        },
                        onCancelOrder = { orderId ->
                            viewModel.cancelCustomerOrder(orderId, "Customer cancelled from app")
                        },
                        onShopNowClick = { currentScreen = Screen.Catalog }
                    )
                }

                Screen.OrderTracking -> {
                    val order = allOrders.find { it.orderId == (activeOrderForTracking?.orderId ?: "") }
                        ?: activeOrderForTracking
                        ?: allOrders.firstOrNull()

                    if (order != null) {
                        OrderTrackingScreen(
                            order = order,
                            isSyncing = isSyncingOrders,
                            onSyncClick = {
                                viewModel.syncOrderLiveStatus(order.orderId) { updated ->
                                    if (updated != null) {
                                        activeOrderForTracking = updated
                                    }
                                }
                            },
                            onCancelOrder = { orderId ->
                                viewModel.cancelCustomerOrder(orderId, "Customer cancelled from app")
                            },
                            onDeleteOrder = { orderId ->
                                viewModel.deleteOrder(orderId)
                            },
                            onBackClick = { currentScreen = Screen.Orders }
                        )
                    }
                }

                Screen.Wishlist -> {
                    WishlistScreen(
                        wishlistItems = wishlistItems,
                        onAddToCart = { wishItem ->
                            val product = allProducts.find { it.id == wishItem.productId }
                            if (product != null) {
                                viewModel.addToCart(product)
                            }
                        },
                        onRemoveItem = { wishItem ->
                            val product = allProducts.find { it.id == wishItem.productId }
                            if (product != null) {
                                viewModel.toggleWishlist(product)
                            }
                        },
                        onExploreProducts = { currentScreen = Screen.Catalog }
                    )
                }

                Screen.Profile -> {
                    ProfileAndAdminScreen(
                        userProfile = userProfile,
                        orders = allOrders,
                        allProducts = allProducts,
                        viewModel = viewModel,
                        onViewOrders = { currentScreen = Screen.Orders },
                        onViewWishlist = { currentScreen = Screen.Wishlist },
                        onTrackOrder = { order ->
                            activeOrderForTracking = order
                            currentScreen = Screen.OrderTracking
                        }
                    )
                }
            }

            // Live 24/7 Support Chat Dialog Modal
            if (isSupportChatOpen) {
                val isAssistantThinking by viewModel.isAssistantThinking.collectAsState()
                val chatSuggestedReplies by viewModel.chatSuggestedReplies.collectAsState()
                SupportChatDialog(
                    messages = chatMessages,
                    isThinking = isAssistantThinking,
                    suggestedReplies = chatSuggestedReplies,
                    onSendMessage = { text -> viewModel.sendMessageToAssistant(text) },
                    onDismiss = { viewModel.openSupportChat(false) }
                )
            }
        }
    }
}
