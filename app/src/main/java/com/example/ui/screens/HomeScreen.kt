package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import coil.compose.SubcomposeAsyncImage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.BrandItem
import com.example.data.model.CategoryItem
import com.example.data.model.HeroBannerItem
import com.example.data.model.Product
import com.example.data.repository.SeedData
import com.example.ui.components.FlashDealTimer
import com.example.ui.components.ProductGridCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    allProducts: List<Product> = emptyList(),
    featuredProducts: List<Product>,
    bestSellerProducts: List<Product>,
    flashDeals: List<Product>,
    categories: List<CategoryItem> = emptyList(),
    heroBanners: List<HeroBannerItem> = emptyList(),
    wishlistProductIds: Set<Long>,
    isBangla: Boolean,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onToggleWishlist: (Product) -> Unit,
    onCategoryClick: (String) -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var emailInput by remember { mutableStateOf("") }
    var isSubscribed by remember { mutableStateOf(false) }
    var selectedCategoryFilter by remember { mutableStateOf<String?>(null) }

    val effectiveAllProducts = if (allProducts.isNotEmpty()) allProducts else (featuredProducts + bestSellerProducts + flashDeals).distinctBy { it.id }

    val categoriesToDisplay = remember(categories, effectiveAllProducts) {
        val baseList = if (categories.isNotEmpty()) categories else SeedData.categories
        baseList.map { cat ->
            val matchingCount = effectiveAllProducts.count { prod ->
                prod.category.equals(cat.name, ignoreCase = true) ||
                prod.category.equals(cat.nameBn, ignoreCase = true) ||
                prod.category.contains(cat.name, ignoreCase = true) ||
                cat.name.contains(prod.category, ignoreCase = true) ||
                prod.subCategory.contains(cat.name, ignoreCase = true)
            }
            val finalCount = if (cat.itemCount > 0) cat.itemCount else matchingCount
            cat.copy(itemCount = finalCount)
        }
    }

    val effectiveHeroBanners = remember(heroBanners, isBangla) {
        if (heroBanners.isNotEmpty()) heroBanners else listOf(
            HeroBannerItem(
                id = "banner_1",
                title = "New Collection Recrsi RE-NY060 200 Hours",
                subtitle = "Bluetooth Neckband • 200h Standby Battery",
                tag = "ORDER NOW",
                startColorHex = 0xFF1E3C72,
                endColorHex = 0xFF2A5298,
                imageUrl = "https://droplomart.com.bd/product/images/363565557pro_mainRecrsi%20RE-NY060%20200%20Hours%20Bluetooth%20Neckband.jpg"
            ),
            HeroBannerItem(
                id = "banner_2",
                title = if (isBangla) "গ্র্যান্ড ইদ ও সামার ধামাকা মেগা সেল!" else "Grand Festival Mega Sale 2026",
                subtitle = if (isBangla) "সব পণ্যে ৭০% পর্যন্ত নিশ্চিত মূল্যছাড়" else "Up to 70% OFF on Top Brands & Fashion",
                tag = "USE COUPON: EID2026",
                startColorHex = 0xFF006C4C,
                endColorHex = 0xFF004D34,
                imageUrl = "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=600&q=80"
            ),
            HeroBannerItem(
                id = "banner_3",
                title = if (isBangla) "এক্সপ্রেস হোম ডেলিভারি মাত্র ২৪ ঘণ্টায়!" else "Fast Express Delivery in 24 Hours",
                subtitle = if (isBangla) "সরাসরি আপনার ঠিকানায় ক্যাশ অন ডেলিভারি" else "Safe Doorstep Delivery with Live Tracking",
                tag = "FREE DELIVERY",
                startColorHex = 0xFFFF6D00,
                endColorHex = 0xFFBF360C,
                imageUrl = "https://images.unsplash.com/photo-1526367790999-0150786686a2?w=600&q=80"
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { effectiveHeroBanners.size })
    val categoriesListState = rememberLazyListState()
    val homeListState = rememberLazyListState()
    val pullToRefreshState = rememberPullToRefreshState()

    val flashDealEndTime = remember { System.currentTimeMillis() + 86400000L * 2 }

    // Auto-scroll pager smoothly without fighting user touch/scroll
    LaunchedEffect(pagerState, effectiveHeroBanners.size) {
        while (effectiveHeroBanners.isNotEmpty()) {
            delay(4500L)
            if (!pagerState.isScrollInProgress && !homeListState.isScrollInProgress) {
                val nextPage = (pagerState.currentPage + 1) % effectiveHeroBanners.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = pullToRefreshState,
        modifier = modifier.fillMaxSize(),
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullToRefreshState,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = MaterialTheme.colorScheme.surface,
                color = MaterialTheme.colorScheme.primary
            )
        }
    ) {
        LazyColumn(
            state = homeListState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_screen_scroll"),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
        // 1. Dynamic Hero Banner Carousel from Laravel API
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7f)
                        .clip(RoundedCornerShape(18.dp))
                ) { page ->
                    val banner = effectiveHeroBanners[page]
                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { onViewAllClick() },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(banner.imageUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = banner.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Pager Indicators
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(effectiveHeroBanners.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(if (isSelected) 18.dp else 6.dp, 6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }
            }
        }

        // 2. Trust Badges
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrustBadgeItem(
                    icon = Icons.Default.Security,
                    title = "100% Genuine",
                    subtitle = "Official Products",
                    modifier = Modifier.weight(1f)
                )
                TrustBadgeItem(
                    icon = Icons.Default.LocalShipping,
                    title = "Delivery Charge",
                    subtitle = "Free Delivery (৳0)",
                    modifier = Modifier.weight(1f)
                )
                TrustBadgeItem(
                    icon = Icons.Default.Payments,
                    title = "COD & bKash",
                    subtitle = "Safe Payment",
                    modifier = Modifier.weight(1f)
                )
                TrustBadgeItem(
                    icon = Icons.AutoMirrored.Filled.Chat,
                    title = "WhatsApp Help",
                    subtitle = "24/7 Live Support",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Dynamic Category Showcase Grid/Carousel with Left/Right Arrows
        item {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBangla) "ক্যাটাগরি সমূহ" else "Categories",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isBangla) "পছন্দের ক্যাটাগরি বেছে নিন" else "Explore by Department",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Navigation arrows < > matching the web header
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .size(32.dp)
                                .clickable {
                                    coroutineScope.launch {
                                        val target = (categoriesListState.firstVisibleItemIndex - 2).coerceAtLeast(0)
                                        categoriesListState.animateScrollToItem(target)
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = "Scroll Left",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .size(32.dp)
                                .clickable {
                                    coroutineScope.launch {
                                        val target = (categoriesListState.firstVisibleItemIndex + 2).coerceAtMost(categoriesToDisplay.size - 1)
                                        categoriesListState.animateScrollToItem(target)
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Scroll Right",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    state = categoriesListState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(categoriesToDisplay, key = { it.name }) { cat ->
                        CategoryCardItem(
                            category = cat,
                            isBangla = isBangla,
                            onClick = { onCategoryClick(cat.name) }
                        )
                    }
                }
            }
        }

        // 4. Flash Deals Section with Live Countdown
        if (flashDeals.isNotEmpty()) {
            item(key = "flash_deals_section") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    FlashDealTimer(
                        endTimeMillis = flashDealEndTime,
                        totalStock = 30,
                        remainingStock = 9
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(flashDeals, key = { it.id }) { product ->
                            Box(modifier = Modifier.width(170.dp)) {
                                ProductGridCard(
                                    product = product,
                                    isInWishlist = wishlistProductIds.contains(product.id),
                                    onProductClick = onProductClick,
                                    onAddToCart = onAddToCart,
                                    onToggleWishlist = onToggleWishlist
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Hot Products Grid
        item(key = "hot_products_section") {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = if (isBangla) "হট প্রোডাক্টস 🔥" else "Hot Products 🔥",
                    subtitle = if (isBangla) "সেরা ডিল ও ট্রেন্ডিং কালেকশন" else "Trending & popular deals directly from store",
                    actionText = if (isBangla) "সব দেখুন" else "View All",
                    onActionClick = onViewAllClick
                )

                Spacer(modifier = Modifier.height(12.dp))

                val itemsToDisplay = (if (featuredProducts.isNotEmpty()) featuredProducts else SeedData.initialProducts).take(4)
                val chunked = itemsToDisplay.chunked(2)

                chunked.forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { product ->
                            Box(modifier = Modifier.weight(1f)) {
                                ProductGridCard(
                                    product = product,
                                    isInWishlist = wishlistProductIds.contains(product.id),
                                    onProductClick = onProductClick,
                                    onAddToCart = onAddToCart,
                                    onToggleWishlist = onToggleWishlist
                                )
                            }
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 6. Best Selling Products
        item(key = "best_selling_section") {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = if (isBangla) "সর্বাধিক বিক্রিত" else "Best Selling Items",
                    subtitle = if (isBangla) "কাস্টমারদের সর্বাধিক পছন্দের তালিকা" else "Highest rated by verified buyers",
                    actionText = if (isBangla) "সব দেখুন" else "View All",
                    onActionClick = onViewAllClick
                )

                Spacer(modifier = Modifier.height(12.dp))

                val bestSellers = if (bestSellerProducts.isNotEmpty()) bestSellerProducts else SeedData.initialProducts
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bestSellers, key = { it.id }) { product ->
                        Box(modifier = Modifier.width(170.dp)) {
                            ProductGridCard(
                                product = product,
                                isInWishlist = wishlistProductIds.contains(product.id),
                                onProductClick = onProductClick,
                                onAddToCart = onAddToCart,
                                onToggleWishlist = onToggleWishlist
                            )
                        }
                    }
                }
            }
        }

        // 7. All Products Section (Header & Filter Chips)
        item(key = "all_products_header") {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = if (isBangla) "সকল পণ্যসমূহ (${effectiveAllProducts.size}টি আইটেম)" else "All Products (${effectiveAllProducts.size} Items)",
                    subtitle = if (isBangla) "আমাদের স্টোরের সকল আসল প্রোডাক্টের তালিকা" else "Explore complete catalog directly from Droplomart store",
                    actionText = if (isBangla) "ফিল্টারসহ দেখুন" else "Full Catalog",
                    onActionClick = onViewAllClick
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick category filter chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryFilter == null,
                            onClick = { selectedCategoryFilter = null },
                            label = { Text(if (isBangla) "সকল" else "All") }
                        )
                    }
                    items(categoriesToDisplay, key = { it.name }) { cat ->
                        FilterChip(
                            selected = selectedCategoryFilter == cat.name,
                            onClick = {
                                selectedCategoryFilter = if (selectedCategoryFilter == cat.name) null else cat.name
                            },
                            label = { Text(if (isBangla) cat.nameBn else cat.name) }
                        )
                    }
                }
            }
        }

        // 7. All Products Items - chunked as true LazyColumn items for optimal memory & 60fps scrolling
        val filteredList = if (selectedCategoryFilter == null) {
            effectiveAllProducts
        } else {
            effectiveAllProducts.filter {
                it.category.equals(selectedCategoryFilter, ignoreCase = true) ||
                it.category.contains(selectedCategoryFilter ?: "", ignoreCase = true)
            }
        }
        val chunkedAll = filteredList.chunked(2)

        items(
            count = chunkedAll.size,
            key = { idx -> "all_prod_row_${chunkedAll[idx].first().id}" }
        ) { idx ->
            val rowItems = chunkedAll[idx]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { product ->
                    Box(modifier = Modifier.weight(1f)) {
                        ProductGridCard(
                            product = product,
                            isInWishlist = wishlistProductIds.contains(product.id),
                            onProductClick = onProductClick,
                            onAddToCart = onAddToCart,
                            onToggleWishlist = onToggleWishlist
                        )
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // 8. Newsletter Subscription Box
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF006C4C)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = Color(0xFFFFD54F),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isBangla) "Droplomart অফার পেতে সাবস্ক্রাইব করুন" else "Subscribe for Exclusive VIP Offers",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (isBangla) "নতুন ছাড়, কুপন কোড ও ফ্ল্যাশ সেলের খবর সরাসরি পান" else "Get promo codes & flash deals delivered directly",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!isSubscribed) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                placeholder = { Text("Enter your email...", fontSize = 12.sp) },
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color.White, RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (emailInput.contains("@")) {
                                        isSubscribed = true
                                        Toast.makeText(context, "Subscribed successfully! Use coupon DROPLO100", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Join", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF86F8CE), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Thank you for subscribing! Check coupon: DROPLO100", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String,
    actionText: String?,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (actionText != null) {
            TextButton(
                onClick = onActionClick,
                contentPadding = PaddingValues(horizontal = 6.dp)
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun TrustBadgeItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CategoryCardItem(
    category: CategoryItem,
    isBangla: Boolean,
    onClick: () -> Unit
) {
    val fallbackVector = remember(category.iconName) {
        when (category.iconName) {
            "spa" -> Icons.Default.Spa
            "kitchen" -> Icons.Default.Kitchen
            "videogame_asset" -> Icons.Default.SportsEsports
            "watch" -> Icons.Default.Watch
            "bolt" -> Icons.Default.Bolt
            "phone_android" -> Icons.Default.PhoneAndroid
            "headphones" -> Icons.Default.Headphones
            else -> Icons.Default.Category
        }
    }

    val effectiveImageUrl = remember(category) {
        if (category.imageUrl.isNotBlank() && category.imageUrl.startsWith("http")) {
            category.imageUrl
        } else {
            val name = (category.name + " " + category.nameBn).lowercase()
            when {
                name.contains("beauty") || name.contains("health") || name.contains("বিউটি") || name.contains("হেলথ") ->
                    "https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=500&q=80"
                name.contains("kitchen") || name.contains("tool") || name.contains("কিচেন") || name.contains("টুলস") ->
                    "https://images.unsplash.com/photo-1556911220-e15b29be8c8f?w=500&q=80"
                name.contains("gadget") || name.contains("access") || name.contains("গ্যাজেট") ->
                    "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500&q=80"
                name.contains("game") || name.contains("gaming") || name.contains("computer") || name.contains("গেমিং") ->
                    "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=500&q=80"
                name.contains("watch") || name.contains("ওয়াচ") ->
                    "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500&q=80"
                name.contains("power") || name.contains("electr") || name.contains("পাওয়ার") || name.contains("ইলেকট্রনিক্স") ->
                    "https://images.unsplash.com/photo-1609592426861-12c8b877f0a8?w=500&q=80"
                name.contains("audio") || name.contains("headphone") || name.contains("ear") || name.contains("হেডফোন") || name.contains("অডিও") ->
                    "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=500&q=80"
                else ->
                    "https://images.unsplash.com/photo-1584269600464-37b1b58a9fe7?w=500&q=80"
            }
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .width(135.dp)
            .clickable { onClick() }
            .testTag("category_card_${category.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Circular Image in soft green container with robust fallback
            Surface(
                shape = CircleShape,
                color = Color(0xFFE8F5E9),
                modifier = Modifier
                    .size(72.dp)
                    .border(
                        1.dp,
                        Color(0xFFC8E6C9),
                        CircleShape
                    )
            ) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(effectiveImageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = category.name,
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFF1F8E9))
                        ) {
                            Icon(
                                imageVector = fallbackVector,
                                contentDescription = category.name,
                                tint = Color(category.bannerColorHex),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    },
                    error = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFF1F8E9))
                        ) {
                            Icon(
                                imageVector = fallbackVector,
                                contentDescription = category.name,
                                tint = Color(category.bannerColorHex),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Category Name
            Text(
                text = if (isBangla) category.nameBn else category.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Items Count Badge (matching screenshot: 4 items / 2 items)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFDCFCE7)
            ) {
                Text(
                    text = if (isBangla) "${category.itemCount}টি আইটেম" else "${category.itemCount} items",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.5.sp
                    ),
                    color = Color(0xFF166534),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun BrandCardItem(
    brand: BrandItem,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .width(130.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = brand.logoText,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = brand.name,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = brand.origin,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
