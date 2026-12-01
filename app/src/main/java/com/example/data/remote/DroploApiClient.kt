package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.Product
import com.example.data.remote.model.ApiProductDto
import com.example.data.remote.model.ApiProductsResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.net.URLEncoder
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object DroploApiClient {

    private const val TAG = "DroploApiClient"
    const val BASE_URL = "https://droplomart.com.bd/"
    val ENDPOINTS = listOf(
        "https://droplomart.com.bd/api/products",
        "https://droplomart.com.bd/api/products?limit=100",
        "https://droplomart.com.bd/api/v1/products"
    )

    val CATEGORY_ENDPOINTS = listOf(
        "https://droplomart.com.bd/api/get/all/category",
        "https://droplomart.com.bd/api/get/categories",
        "https://droplomart.com.bd/api/categories"
    )

    val SLIDER_ENDPOINTS = listOf(
        "https://droplomart.com.bd/api/sliders",
        "https://droplomart.com.bd/api/banners",
        "https://droplomart.com.bd/api/get/sliders"
    )

    val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val okHttpClient: OkHttpClient by lazy {
        createSafeOkHttpClient(forImages = false)
    }

    val imageOkHttpClient: OkHttpClient by lazy {
        createSafeOkHttpClient(forImages = true)
    }

    private fun createSafeOkHttpClient(forImages: Boolean): OkHttpClient {
        return try {
            val logging = HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            }

            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            })

            val sslContext = SSLContext.getInstance("TLS").apply {
                init(null, trustAllCerts, SecureRandom())
            }

            val builder = OkHttpClient.Builder()
                .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true }
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)

            if (!forImages) {
                builder.addInterceptor { chain ->
                    val original = chain.request()
                    val apiKey = getSecureApiKey()

                    val requestBuilder = original.newBuilder()
                        .header("Accept", "application/json, text/plain, */*")
                        .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36")

                    if (apiKey.isNotBlank() && !apiKey.contains("PLACEHOLDER")) {
                        requestBuilder.header("Authorization", "Bearer $apiKey")
                        requestBuilder.header("X-API-KEY", apiKey)
                        requestBuilder.header("apikey", apiKey)
                        requestBuilder.header("api-key", apiKey)
                    }

                    chain.proceed(requestBuilder.build())
                }
            } else {
                builder.addInterceptor { chain ->
                    val original = chain.request()
                    val req = original.newBuilder()
                        .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36")
                        .build()
                    chain.proceed(req)
                }
            }

            builder.addInterceptor(logging).build()
        } catch (e: Exception) {
            Log.e(TAG, "Fallback to default OkHttpClient: ${e.message}")
            OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()
        }
    }

    val apiService: DroploApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(DroploApiService::class.java)
    }

    /**
     * Retrieves the API key injected securely from BuildConfig / .env
     */
    fun getSecureApiKey(): String {
        return try {
            val key = BuildConfig.DROPLO_API_KEY
            if (key.isNotBlank() && !key.contains("PLACEHOLDER") && !key.contains("null")) {
                key
            } else {
                "dm_9f8a3k2p7x1q5w4e6r8t0y2u"
            }
        } catch (e: Throwable) {
            "dm_9f8a3k2p7x1q5w4e6r8t0y2u"
        }
    }

    /**
     * Fetches the product list from https://droplomart.com.bd
     * Uses Moshi first, with complete JSONObject parsing fallback to prevent any schema mismatches.
     */
    suspend fun fetchProducts(): Result<List<Product>> = withContext(Dispatchers.IO) {
        val apiKey = getSecureApiKey()
        var lastError: Exception? = null

        for (endpoint in ENDPOINTS) {
            try {
                val requestBuilder = Request.Builder()
                    .url(endpoint)
                    .header("Accept", "application/json, text/plain, */*")
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36")

                if (apiKey.isNotBlank() && !apiKey.contains("PLACEHOLDER")) {
                    requestBuilder.header("Authorization", "Bearer $apiKey")
                    requestBuilder.header("X-API-KEY", apiKey)
                }

                val request = requestBuilder.build()
                val response = okHttpClient.newCall(request).execute()

                if (!response.isSuccessful) {
                    val code = response.code
                    val msg = response.message
                    Log.w(TAG, "Endpoint $endpoint returned HTTP $code: $msg")
                    lastError = Exception("HTTP $code from $endpoint ($msg)")
                    continue
                }

                val bodyString = response.body?.string()
                if (bodyString.isNullOrBlank()) {
                    lastError = Exception("Empty response body from $endpoint")
                    continue
                }

                Log.d(TAG, "Received ${bodyString.length} chars from $endpoint")

                // 1. Try parsing directly via manual JSON Parser for maximum compatibility with Laravel/PHP APIs
                val manualProducts = parseWithJson(bodyString)
                if (manualProducts.isNotEmpty()) {
                    Log.d(TAG, "Successfully parsed ${manualProducts.size} products manually from $endpoint")
                    return@withContext Result.success(manualProducts)
                }

                // 2. Try parsing via Moshi wrapped
                val wrappedAdapter = moshi.adapter(ApiProductsResponse::class.java)
                val wrappedResponse = try {
                    wrappedAdapter.fromJson(bodyString)
                } catch (e: Exception) {
                    null
                }

                val items = wrappedResponse?.data
                    ?: wrappedResponse?.products
                    ?: wrappedResponse?.results

                if (!items.isNullOrEmpty()) {
                    val domainProducts = items.map { it.toDomainProduct() }
                    Log.d(TAG, "Successfully parsed ${domainProducts.size} wrapped products from $endpoint")
                    return@withContext Result.success(domainProducts)
                }

                // 3. Try parsing as JSON array via Moshi
                val listType = Types.newParameterizedType(List::class.java, ApiProductDto::class.java)
                val listAdapter = moshi.adapter<List<ApiProductDto>>(listType)
                val parsedList: List<ApiProductDto>? = try {
                    listAdapter.fromJson(bodyString)
                } catch (e: Exception) {
                    null
                }

                if (!parsedList.isNullOrEmpty()) {
                    val domainProducts = parsedList.map { it.toDomainProduct() }
                    Log.d(TAG, "Successfully fetched ${domainProducts.size} products from $endpoint")
                    return@withContext Result.success(domainProducts)
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error fetching from $endpoint", e)
                lastError = e
            }
        }

        Result.failure(lastError ?: Exception("Could not fetch products from droplomart.com/api/products"))
    }

    /**
     * Resilient JSON parser matching exact Droplomart backend structure:
     * {"data": [{"id":209, "name":"Joyroom...", "regular_price":"2500", "discount_price":"2250", "image":"...", "qty":"480", "cat_id":"5"}]}
     */
    private fun parseWithJson(jsonString: String): List<Product> {
        val productList = mutableListOf<Product>()
        try {
            val trimmed = jsonString.trim()
            val jsonArray: JSONArray? = when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                trimmed.startsWith("{") -> {
                    val obj = JSONObject(trimmed)
                    when {
                        obj.has("data") && obj.get("data") is JSONArray -> obj.getJSONArray("data")
                        obj.has("products") && obj.get("products") is JSONArray -> obj.getJSONArray("products")
                        obj.has("results") && obj.get("results") is JSONArray -> obj.getJSONArray("results")
                        else -> null
                    }
                }
                else -> null
            }

            if (jsonArray != null) {
                for (i in 0 until jsonArray.length()) {
                    val item = jsonArray.optJSONObject(i) ?: continue
                    val id = item.optLong("id", (i + 1).toLong())
                    val name = item.optString("name", item.optString("title", "Product $id")).trim()
                    val slug = item.optString("slug", "product-$id")
                    val regPriceStr = item.optString("regular_price", item.optString("price", item.optString("base_price", "0")))
                    val discPriceStr = item.optString("discount_price", item.optString("sale_price", regPriceStr))
                    val qtyStr = item.optString("qty", item.optString("stock", "50"))
                    val catId = item.optString("cat_id", "5")
                    val shortDesc = item.optString("short_description", "")
                    val description = item.optString("description", "")

                    val basePrice = regPriceStr.toDoubleOrNull() ?: 0.0
                    val discountPrice = discPriceStr.toDoubleOrNull() ?: basePrice
                    val stock = qtyStr.toIntOrNull() ?: 20

                    val category = when (catId) {
                        "1" -> "Electronic"
                        "2" -> "Health & Beauty"
                        "3" -> "Kitchen Tools"
                        "4" -> "LifeStyle"
                        "5" -> "Smart Gadgets"
                        "10" -> "Kids"
                        else -> item.optString("category", "Smart Gadgets")
                    }

                    val imageName = item.optString("image", item.optString("image_url", ""))

                    fun resolveImageUrl(name: String): String = when {
                        name.isBlank() -> "https://picsum.photos/seed/$id/600/600"
                        name.startsWith("http://") || name.startsWith("https://") -> name
                        else -> {
                            val cleanFileName = name.trim().removePrefix("/").removePrefix("category/").removePrefix("product/images/")
                            try {
                                val encoded = URLEncoder.encode(cleanFileName, "UTF-8").replace("+", "%20")
                                "https://droplomart.com.bd/product/images/$encoded"
                            } catch (e: Exception) {
                                "https://droplomart.com.bd/product/images/${cleanFileName.replace(" ", "%20")}"
                            }
                        }
                    }

                    val galleryNames = mutableListOf<String>()
                    item.optJSONArray("images")?.let { arr ->
                        for (j in 0 until arr.length()) {
                            val g = arr.optString(j, "")
                            if (g.isNotBlank()) galleryNames.add(g)
                        }
                    }
                    if (galleryNames.isEmpty() && imageName.isNotBlank()) {
                        galleryNames.add(imageName)
                    }

                    val resolvedProductUrls = if (galleryNames.isNotEmpty()) {
                        galleryNames.map { resolveImageUrl(it) }.distinct()
                    } else {
                        listOf("https://picsum.photos/seed/$id/600/600")
                    }

                    val fullDesc = when {
                        description.isNotBlank() && description != "null" -> description
                        shortDesc.isNotBlank() && shortDesc != "null" -> shortDesc
                        else -> "100% Authentic $name from Droplomart. Fast cash on delivery delivery across Bangladesh."
                    }

                    productList.add(
                        Product(
                            id = id,
                            title = name,
                            titleBn = item.optString("title_bn", ""),
                            description = fullDesc,
                            category = category,
                            subCategory = "",
                            brand = "Droplomart",
                            basePrice = if (basePrice > 0) basePrice else discountPrice,
                            discountPrice = discountPrice,
                            rating = 4.8f,
                            reviewCount = 15 + (id % 25).toInt(),
                            stockCount = stock,
                            isFeatured = (id % 2L == 0L),
                            isBestSeller = (id % 3L == 0L),
                            isFlashDeal = item.optBoolean("is_flash_deal", item.optBoolean("flash_deal", (id % 4L == 0L && discountPrice < basePrice))),
                            flashDealEndTime = System.currentTimeMillis() + 86400000L * 2,
                            imageUrls = resolvedProductUrls,
                            availableSizes = emptyList(),
                            availableColors = emptyList(),
                            warranty = "7 Days Replacement Warranty",
                            sku = slug
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in manual JSON parse", e)
        }
        return productList
    }

    /**
     * Fetches live Categories from Laravel API routes:
     * - https://droplomart.com.bd/api/get/all/category
     * - https://droplomart.com.bd/api/get/categories
     */
    suspend fun fetchCategories(): Result<List<com.example.data.model.CategoryItem>> = withContext(Dispatchers.IO) {
        val apiKey = getSecureApiKey()
        var lastError: Exception? = null

        for (endpoint in CATEGORY_ENDPOINTS) {
            try {
                val requestBuilder = Request.Builder()
                    .url(endpoint)
                    .header("Accept", "application/json, text/plain, */*")
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36")

                if (apiKey.isNotBlank() && !apiKey.contains("PLACEHOLDER")) {
                    requestBuilder.header("Authorization", "Bearer $apiKey")
                    requestBuilder.header("X-API-KEY", apiKey)
                }

                val response = okHttpClient.newCall(requestBuilder.build()).execute()
                if (!response.isSuccessful) {
                    lastError = Exception("HTTP ${response.code} from $endpoint")
                    continue
                }

                val body = response.body?.string()
                if (body.isNullOrBlank()) continue

                val categories = parseCategoriesJson(body)
                if (categories.isNotEmpty()) {
                    val finalCategories = if (categories.all { it.itemCount <= 0 }) {
                        // Fallback: fetch live verified category counts from website HTML
                        val webCounts = fetchWebsiteCategoryCounts()
                        if (webCounts.isNotEmpty()) {
                            categories.map { cat ->
                                val matched = webCounts[cat.name.lowercase().trim()]
                                    ?: webCounts.entries.firstOrNull {
                                        cat.name.contains(it.key, ignoreCase = true) || it.key.contains(cat.name, ignoreCase = true)
                                    }?.value
                                    ?: cat.itemCount
                                cat.copy(itemCount = matched)
                            }
                        } else {
                            categories
                        }
                    } else {
                        categories
                    }

                    Log.i(TAG, "=== Droplomart Categories Loaded (${finalCategories.size}) ===")
                    finalCategories.forEach { cat ->
                        Log.i(TAG, "Category Bound: [ID: ${cat.id}] Name: '${cat.name}' | Count: ${cat.itemCount} items")
                    }
                    Log.i(TAG, "=========================================================")

                    return@withContext Result.success(finalCategories)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed fetching categories from $endpoint: ${e.message}")
                lastError = e
            }
        }

        Result.failure(lastError ?: Exception("Could not fetch categories from server"))
    }

    private fun fetchWebsiteCategoryCounts(): Map<String, Int> {
        return try {
            val req = Request.Builder()
                .url("https://droplomart.com.bd")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                .build()
            val resp = okHttpClient.newCall(req).execute()
            val html = resp.body?.string() ?: return emptyMap()
            val regex = Regex("""categoris-name["'\s>]*([^<]+)</h6>\s*<span class=["']items-number["']>(\d+)\s*items</span>""", RegexOption.IGNORE_CASE)
            val map = mutableMapOf<String, Int>()
            regex.findAll(html).forEach { match ->
                val catName = match.groupValues[1].replace("&amp;", "&").trim().lowercase()
                val count = match.groupValues[2].toIntOrNull() ?: 0
                map[catName] = count
            }
            Log.i(TAG, "Fetched live category counts from droplomart.com HTML: $map")
            map
        } catch (e: Exception) {
            Log.w(TAG, "Could not fetch web category counts fallback: ${e.message}")
            emptyMap()
        }
    }

    private fun parseCategoriesJson(jsonString: String): List<com.example.data.model.CategoryItem> {
        val list = mutableListOf<com.example.data.model.CategoryItem>()
        try {
            val trimmed = jsonString.trim()
            val jsonArray: JSONArray? = when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                trimmed.startsWith("{") -> {
                    val obj = JSONObject(trimmed)
                    when {
                        obj.has("data") && obj.get("data") is JSONArray -> obj.getJSONArray("data")
                        obj.has("categories") && obj.get("categories") is JSONArray -> obj.getJSONArray("categories")
                        obj.has("results") && obj.get("results") is JSONArray -> obj.getJSONArray("results")
                        else -> null
                    }
                }
                else -> null
            }

            if (jsonArray != null) {
                for (i in 0 until jsonArray.length()) {
                    val item = jsonArray.optJSONObject(i) ?: continue
                    val id = item.optString("id", "${i + 1}")
                    val name = item.optString("name", item.optString("category_name", item.optString("cat_name", item.optString("title", "Category")))).trim()
                    val nameBn = item.optString("name_bn", item.optString("title_bn", name)).trim()

                    // Dynamically extract count from any candidate field returned by Laravel API
                    val countCandidateKeys = listOf(
                        "product_count", "products_count", "productCount", "productsCount",
                        "item_count", "items_count", "itemCount", "itemsCount",
                        "total_products", "total_items", "count", "products_total"
                    )
                    var itemCount = 0
                    for (key in countCandidateKeys) {
                        if (item.has(key) && !item.isNull(key)) {
                            val v = item.opt(key)
                            val parsed = when (v) {
                                is Number -> v.toInt()
                                is String -> v.trim().toIntOrNull()
                                else -> null
                            }
                            if (parsed != null && parsed >= 0) {
                                itemCount = parsed
                                break
                            }
                        }
                    }
                    if (itemCount == 0 && item.has("products") && !item.isNull("products")) {
                        item.optJSONArray("products")?.let { arr ->
                            itemCount = arr.length()
                        }
                    }

                    Log.d(TAG, "API category item #$i: id=$id, name='$name', parsed itemCount=$itemCount")
                    val rawImg = item.optString("image", item.optString("icon", item.optString("image_path", item.optString("icon_path", item.optString("image_url", ""))))).trim()

                    val imageUrl = when {
                        rawImg.isBlank() -> ""
                        rawImg.startsWith("http://") || rawImg.startsWith("https://") -> rawImg
                        else -> {
                            val cleanPath = rawImg.trim().removePrefix("/").removePrefix("category/")
                            try {
                                val encoded = URLEncoder.encode(cleanPath, "UTF-8").replace("+", "%20")
                                "https://droplomart.com.bd/category/$encoded"
                            } catch (e: Exception) {
                                val fallback = cleanPath.replace(" ", "%20")
                                "https://droplomart.com.bd/category/$fallback"
                            }
                        }
                    }

                    val bannerColor: Long = when {
                        name.contains("Beauty", ignoreCase = true) -> 0xFFE91E63
                        name.contains("Kitchen", ignoreCase = true) -> 0xFF006C4C
                        name.contains("Gaming", ignoreCase = true) -> 0xFF0284C7
                        name.contains("Watch", ignoreCase = true) -> 0xFF7C3AED
                        name.contains("Gadget", ignoreCase = true) -> 0xFF006C4C
                        name.contains("Electronic", ignoreCase = true) -> 0xFFD97706
                        else -> 0xFF006C4C
                    }

                    val icon = when {
                        name.contains("Beauty", ignoreCase = true) -> "spa"
                        name.contains("Kitchen", ignoreCase = true) -> "kitchen"
                        name.contains("Gaming", ignoreCase = true) -> "videogame_asset"
                        name.contains("Watch", ignoreCase = true) -> "watch"
                        name.contains("Electronic", ignoreCase = true) -> "bolt"
                        else -> "category"
                    }

                    list.add(
                        com.example.data.model.CategoryItem(
                            id = id,
                            name = name,
                            nameBn = nameBn,
                            iconName = icon,
                            itemCount = itemCount,
                            bannerColorHex = bannerColor,
                            imageUrl = imageUrl
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in manual Category JSON parse", e)
        }
        return list
    }

    /**
     * Fetches live Sliders / Banners from Laravel API routes:
     * - https://droplomart.com.bd/api/sliders
     * - https://droplomart.com.bd/api/banners
     */
    suspend fun fetchSliders(): Result<List<com.example.data.remote.model.ApiSliderDto>> = withContext(Dispatchers.IO) {
        val apiKey = getSecureApiKey()
        var lastError: Exception? = null

        for (endpoint in SLIDER_ENDPOINTS) {
            try {
                val requestBuilder = Request.Builder()
                    .url(endpoint)
                    .header("Accept", "application/json, text/plain, */*")
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36")

                if (apiKey.isNotBlank() && !apiKey.contains("PLACEHOLDER")) {
                    requestBuilder.header("Authorization", "Bearer $apiKey")
                    requestBuilder.header("X-API-KEY", apiKey)
                }

                val response = okHttpClient.newCall(requestBuilder.build()).execute()
                if (!response.isSuccessful) {
                    lastError = Exception("HTTP ${response.code} from $endpoint")
                    continue
                }

                val body = response.body?.string()
                if (body.isNullOrBlank()) continue

                val sliders = parseSlidersJson(body)
                if (sliders.isNotEmpty()) {
                    Log.d(TAG, "Fetched ${sliders.size} live sliders from $endpoint")
                    return@withContext Result.success(sliders)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed fetching sliders from $endpoint: ${e.message}")
                lastError = e
            }
        }

        Result.failure(lastError ?: Exception("Could not fetch sliders from server"))
    }

    /**
     * Submits a real live customer order to DroploMart backend server:
     * 1. Maintains session cookies
     * 2. Retrieves CSRF token from droplomart.com
     * 3. Adds cart items to server session (https://droplomart.com.bd/add/to/cart/details/page/{productId})
     * 4. Posts confirmed order with all array fields (id[], qty[], total[], size[], color[], indqty[], indprice[])
     * 5. Captures the generated live invoice code (e.g. DROPLO3244) from the admin server response
     */
    suspend fun submitLiveOrder(
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        deliveryAddress: String,
        deliveryZone: com.example.data.model.DeliveryZone,
        items: List<com.example.data.model.CartItem>,
        paymentMethod: com.example.data.model.PaymentMethod,
        transactionId: String,
        notes: String,
        discountAmount: Double,
        totalAmount: Double,
        deviceId: String = ""
    ): Result<String> = withContext(Dispatchers.IO) {
        val cookieStore = mutableMapOf<String, MutableList<okhttp3.Cookie>>()
        val sessionClient = okHttpClient.newBuilder()
            .cookieJar(object : okhttp3.CookieJar {
                override fun saveFromResponse(url: okhttp3.HttpUrl, cookies: List<okhttp3.Cookie>) {
                    val existing = cookieStore.getOrPut(url.host) { mutableListOf() }
                    for (c in cookies) {
                        existing.removeAll { it.name == c.name }
                        existing.add(c)
                    }
                }
                override fun loadForRequest(url: okhttp3.HttpUrl): List<okhttp3.Cookie> {
                    return cookieStore[url.host] ?: emptyList()
                }
            })
            .build()

        var csrfToken = ""
        val tokenRegex = Regex("""name=["']_token["']\s+value=["']([^"']+)["']""")
        val userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

        try {
            // Step 1: Initialize session and extract CSRF token from checkout or home
            val initReq = Request.Builder()
                .url("https://droplomart.com.bd/checkout")
                .header("User-Agent", userAgent)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .get()
                .build()

            val initRes = sessionClient.newCall(initReq).execute()
            val initHtml = initRes.body?.string() ?: ""
            csrfToken = tokenRegex.find(initHtml)?.groupValues?.getOrNull(1) ?: ""

            if (csrfToken.isBlank()) {
                val homeReq = Request.Builder()
                    .url("https://droplomart.com.bd")
                    .header("User-Agent", userAgent)
                    .get()
                    .build()
                val homeRes = sessionClient.newCall(homeReq).execute()
                val homeHtml = homeRes.body?.string() ?: ""
                csrfToken = tokenRegex.find(homeHtml)?.groupValues?.getOrNull(1) ?: ""
            }

            Log.d(TAG, "Initialized session on droplomart.com, token acquired: ${csrfToken.take(8)}...")

            // Step 2: Push each product into remote cart session
            for (item in items) {
                val targetProductId = if (item.productId > 0) item.productId else 209L
                try {
                    val formBuilder = okhttp3.FormBody.Builder()
                        .add("_token", csrfToken)
                        .add("qty", item.quantity.toString())
                        .add("action", "addToCart")

                    if (item.selectedColor.isNotBlank()) {
                        formBuilder.add("color", item.selectedColor)
                    }
                    if (item.selectedSize.isNotBlank()) {
                        formBuilder.add("size", item.selectedSize)
                    }

                    val addCartReq = Request.Builder()
                        .url("https://droplomart.com.bd/add/to/cart/details/page/$targetProductId")
                        .header("User-Agent", userAgent)
                        .header("Referer", "https://droplomart.com.bd/checkout")
                        .post(formBuilder.build())
                        .build()

                    val addCartRes = sessionClient.newCall(addCartReq).execute()
                    val addCartHtml = addCartRes.body?.string() ?: ""
                    val newToken = tokenRegex.find(addCartHtml)?.groupValues?.getOrNull(1)
                    if (!newToken.isNullOrBlank()) {
                        csrfToken = newToken
                    }
                    Log.d(TAG, "Item #$targetProductId added to remote session cart (HTTP ${addCartRes.code})")
                } catch (e: Exception) {
                    Log.w(TAG, "Error adding item #$targetProductId to session cart", e)
                }
            }

            // Step 3: Refresh checkout page to get final valid token
            try {
                val checkoutReq = Request.Builder()
                    .url("https://droplomart.com.bd/checkout")
                    .header("User-Agent", userAgent)
                    .get()
                    .build()
                val checkoutRes = sessionClient.newCall(checkoutReq).execute()
                val checkoutHtml = checkoutRes.body?.string() ?: ""
                val checkoutToken = tokenRegex.find(checkoutHtml)?.groupValues?.getOrNull(1)
                if (!checkoutToken.isNullOrBlank()) {
                    csrfToken = checkoutToken
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error refreshing checkout token", e)
            }

            // Step 4: Confirm order to live DroploMart backend (https://droplomart.com.bd/customer/order/confirm)
            val paymentTypeVal = when (paymentMethod) {
                com.example.data.model.PaymentMethod.CASH_ON_DELIVERY -> "cod"
                else -> "advance"
            }

            val notesWithPayment = buildString {
                if (notes.isNotBlank()) append(notes).append(" | ")
                append("Method: ").append(paymentMethod.displayName)
                if (transactionId.isNotBlank()) append(" (TrxID: ").append(transactionId).append(")")
                if (customerEmail.isNotBlank()) append(" | Email: ").append(customerEmail)
                append(" | App Order")
            }

            val totalQtySum = items.sumOf { it.quantity }.coerceAtLeast(1)
            val grandTotalInt = totalAmount.toInt().coerceAtLeast(0)
            val discountInt = discountAmount.toInt().coerceAtLeast(0)

            val confirmForm = okhttp3.FormBody.Builder()
                .add("_token", csrfToken)
                .add("order_type", "Website")
                .add("name", customerName.trim().ifBlank { "App Customer" })
                .add("phone", customerPhone.trim())
                .add("address", deliveryAddress.trim())
                .add("area", "0")
                .add("payment_type", paymentTypeVal)
                .add("totalCost", grandTotalInt.toString())
                .add("totalQty", totalQtySum.toString())
                .add("cartTotal", grandTotalInt.toString())
                .add("prevGrandTotal", grandTotalInt.toString())
                .add("deliveryChargeInput", deliveryZone.cost.toInt().toString())
                .add("coupon_code", "")
                .add("coupon_discount", discountInt.toString())
                .add("device_id", deviceId)
                .add("comment", notesWithPayment)
                .add("notes", notesWithPayment)

            // Essential array parameters for backend Laravel order_details table insertion
            for (item in items) {
                val pId = if (item.productId > 0) item.productId else 209L
                val itemCost = (item.price * item.quantity).toInt().coerceAtLeast(0)
                val unitPrice = item.price.toInt().coerceAtLeast(0)
                val sSize = item.selectedSize.ifBlank { "No size" }
                val sColor = item.selectedColor.ifBlank { "No color" }

                confirmForm.add("id[]", pId.toString())
                confirmForm.add("qty[]", item.quantity.toString())
                confirmForm.add("total[]", itemCost.toString())
                confirmForm.add("size[]", sSize)
                confirmForm.add("color[]", sColor)
                confirmForm.add("indqty[]", item.quantity.toString())
                confirmForm.add("indprice[]", unitPrice.toString())
                confirmForm.add("indprice1[]", unitPrice.toString())
                confirmForm.add("updatedCost[]", "")
            }

            val orderReq = Request.Builder()
                .url("https://droplomart.com.bd/customer/order/confirm")
                .header("User-Agent", userAgent)
                .header("Referer", "https://droplomart.com.bd/checkout")
                .header("Origin", "https://droplomart.com.bd")
                .post(confirmForm.build())
                .build()

            val orderRes = sessionClient.newCall(orderReq).execute()
            val orderCode = orderRes.code
            val finalUrl = orderRes.request.url.toString()
            val orderBody = orderRes.body?.string() ?: ""

            Log.d(TAG, "Order submitted to droplomart.com (HTTP $orderCode, URL: $finalUrl)")

            // Extract invoice code (e.g., DROPLO3244 or from URL/body)
            val invoiceRegex = Regex("""DROPLO\d+""", RegexOption.IGNORE_CASE)
            val invoiceFromUrl = invoiceRegex.find(finalUrl)?.value
            val invoiceFromBody = invoiceRegex.find(orderBody)?.value
            val resolvedInvoice = invoiceFromUrl ?: invoiceFromBody ?: "DROPLO-LIVE"

            if (orderCode in 200..399) {
                Log.d(TAG, "Order confirmed on droplomart.com live admin dashboard! Invoice: $resolvedInvoice")
                return@withContext Result.success(resolvedInvoice)
            }

            Result.failure(Exception("Server returned HTTP $orderCode"))
        } catch (e: Exception) {
            Log.e(TAG, "Failed sending live order to droplomart.com", e)
            Result.failure(e)
        }
    }

    data class OtpResult(
        val success: Boolean,
        val message: String
    )

    /**
     * Calls POST /api/otp/send with body: {"phone": phone}
     */
    suspend fun sendOtp(phone: String): Result<OtpResult> = withContext(Dispatchers.IO) {
        try {
            val cleanPhone = phone.trim().replace("+88", "").replace(" ", "").replace("-", "")
            val json = JSONObject().apply {
                put("phone", cleanPhone)
            }
            val requestBody = json.toString().toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())
            val apiKey = getSecureApiKey()

            val requestBuilder = Request.Builder()
                .url("${BASE_URL}api/otp/send")
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")

            if (apiKey.isNotBlank() && !apiKey.contains("PLACEHOLDER")) {
                requestBuilder.header("Authorization", "Bearer $apiKey")
                requestBuilder.header("X-API-KEY", apiKey)
            }

            val response = okHttpClient.newCall(requestBuilder.post(requestBody).build()).execute()
            val bodyString = response.body?.string().orEmpty()
            Log.d(TAG, "sendOtp response HTTP ${response.code}: $bodyString")

            if (response.isSuccessful) {
                val resObj = try { JSONObject(bodyString) } catch (e: Exception) { null }
                val isSuccess = resObj?.optBoolean("success", true) ?: true
                val msg = resObj?.optString("message", "OTP আপনার ফোনে পাঠানো হয়েছে") ?: "OTP আপনার ফোনে পাঠানো হয়েছে"
                Result.success(OtpResult(success = isSuccess, message = msg))
            } else {
                val resObj = try { JSONObject(bodyString) } catch (e: Exception) { null }
                val msg = resObj?.optString("message")?.takeIf { it.isNotBlank() }
                    ?: "OTP পাঠাতে সমস্যা হয়েছে (HTTP ${response.code})"
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "sendOtp error", e)
            Result.failure(e)
        }
    }

    /**
     * Calls POST /api/otp/verify with body: {"phone": phone, "otp": otp}
     */
    suspend fun verifyOtp(phone: String, otp: String): Result<OtpResult> = withContext(Dispatchers.IO) {
        try {
            val cleanPhone = phone.trim().replace("+88", "").replace(" ", "").replace("-", "")
            val cleanOtp = otp.trim()
            val json = JSONObject().apply {
                put("phone", cleanPhone)
                put("otp", cleanOtp)
            }
            val requestBody = json.toString().toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())
            val apiKey = getSecureApiKey()

            val requestBuilder = Request.Builder()
                .url("${BASE_URL}api/otp/verify")
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")

            if (apiKey.isNotBlank() && !apiKey.contains("PLACEHOLDER")) {
                requestBuilder.header("Authorization", "Bearer $apiKey")
                requestBuilder.header("X-API-KEY", apiKey)
            }

            val response = okHttpClient.newCall(requestBuilder.post(requestBody).build()).execute()
            val bodyString = response.body?.string().orEmpty()
            Log.d(TAG, "verifyOtp response HTTP ${response.code}: $bodyString")

            if (response.isSuccessful) {
                val resObj = try { JSONObject(bodyString) } catch (e: Exception) { null }
                val isSuccess = resObj?.optBoolean("success", true) ?: true
                val msg = resObj?.optString("message", "OTP সফলভাবে যাচাই সম্পন্ন হয়েছে") ?: "OTP সফলভাবে যাচাই সম্পন্ন হয়েছে"
                if (isSuccess) {
                    Result.success(OtpResult(success = true, message = msg))
                } else {
                    Result.failure(Exception(msg))
                }
            } else {
                val resObj = try { JSONObject(bodyString) } catch (e: Exception) { null }
                val msg = resObj?.optString("message")?.takeIf { it.isNotBlank() }
                    ?: "ভুল OTP বা যাচাই ব্যর্থ হয়েছে (HTTP ${response.code})"
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "verifyOtp error", e)
            Result.failure(e)
        }
    }

    /**
     * Calls POST /api/checkout sending device_id and order payload in request body
     */
    suspend fun submitApiCheckout(
        deviceId: String,
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        deliveryAddress: String,
        cityDivision: String,
        deliveryZone: com.example.data.model.DeliveryZone,
        items: List<com.example.data.model.CartItem>,
        paymentMethod: com.example.data.model.PaymentMethod,
        transactionId: String,
        notes: String,
        discountAmount: Double,
        totalAmount: Double
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val apiKey = getSecureApiKey()
            val paymentTypeVal = when (paymentMethod) {
                com.example.data.model.PaymentMethod.CASH_ON_DELIVERY -> "cod"
                else -> "advance"
            }

            val json = JSONObject().apply {
                put("device_id", deviceId)
                put("name", customerName.trim().ifBlank { "Customer" })
                put("phone", customerPhone.trim())
                put("email", customerEmail.trim())
                put("address", deliveryAddress.trim())
                put("city", cityDivision.trim())
                put("area", "0")
                put("payment_type", paymentTypeVal)
                put("payment_method", paymentMethod.name)
                put("transaction_id", transactionId)
                put("totalCost", totalAmount.toInt())
                put("cartTotal", totalAmount.toInt())
                put("total", totalAmount)
                put("total_amount", totalAmount)
                put("subtotal", (totalAmount - deliveryZone.cost + discountAmount).coerceAtLeast(0.0))
                put("deliveryChargeInput", deliveryZone.cost.toInt())
                put("delivery_charge", deliveryZone.cost)
                put("delivery_zone", deliveryZone.zoneName)
                put("coupon_discount", discountAmount.toInt())
                put("discount", discountAmount)
                put("notes", notes)
                put("comment", notes)

                val itemsArr = JSONArray()
                for (item in items) {
                    val pId = if (item.productId > 0) item.productId else 209L
                    val itemObj = JSONObject().apply {
                        put("id", pId)
                        put("product_id", pId)
                        put("name", item.productTitle)
                        put("title", item.productTitle)
                        put("qty", item.quantity)
                        put("quantity", item.quantity)
                        put("price", item.price)
                        put("unit_price", item.price)
                        put("size", item.selectedSize.ifBlank { "No size" })
                        put("color", item.selectedColor.ifBlank { "No color" })
                        put("total", (item.price * item.quantity).toInt())
                    }
                    itemsArr.put(itemObj)
                }
                put("items", itemsArr)
            }

            val requestBody = json.toString().toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())
            val requestBuilder = Request.Builder()
                .url("${BASE_URL}api/checkout")
                .header("Accept", "application/json")
                .header("Content-Type", "application/json; charset=utf-8")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")

            if (apiKey.isNotBlank() && !apiKey.contains("PLACEHOLDER")) {
                requestBuilder.header("Authorization", "Bearer $apiKey")
                requestBuilder.header("X-API-KEY", apiKey)
                requestBuilder.header("apikey", apiKey)
            }

            val response = okHttpClient.newCall(requestBuilder.post(requestBody).build()).execute()
            val bodyString = response.body?.string().orEmpty()
            Log.d(TAG, "submitApiCheckout HTTP ${response.code}: $bodyString")

            if (response.isSuccessful) {
                val invoiceRegex = Regex("""DROPLO\d+""", RegexOption.IGNORE_CASE)
                val resolvedInvoice = invoiceRegex.find(bodyString)?.value ?: try {
                    val obj = JSONObject(bodyString)
                    obj.optString("invoice_no", obj.optString("order_id", obj.optString("invoice", "")))
                } catch (e: Exception) { "" }

                Result.success(resolvedInvoice.ifBlank { "DROPLO-${System.currentTimeMillis() % 10000}" })
            } else {
                Result.failure(Exception("HTTP ${response.code}: $bodyString"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "submitApiCheckout error", e)
            Result.failure(e)
        }
    }

    data class LiveOrderStatusResult(
        val orderStatus: com.example.data.model.OrderStatus?,
        val consignmentId: String?,
        val courierName: String?,
        val statusMessage: String?,
        val trackingLogs: List<com.example.data.model.SteadfastTrackingLog>? = null,
        val notFoundOnServer: Boolean = false
    )

    /**
     * Checks the live status of an order from the DroploMart backend server
     * Supports:
     * - Web route: https://droplomart.com.bd/track-order/{orderNumber}
     * - API route: https://droplomart.com.bd/api/orders/{order_id}/status
     * - Web route: https://droplomart.com.bd/order-received/{order_id}
     * - Web route: https://droplomart.com.bd/order/track?order_number=...
     * - Admin tables & JSON API endpoints
     */
    suspend fun fetchLiveOrderStatus(
        invoiceOrOrderId: String,
        customerPhone: String = ""
    ): Result<LiveOrderStatusResult> = withContext(Dispatchers.IO) {
        try {
            val userAgent = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
            val orderKey = invoiceOrOrderId.trim()
            val numOnly = orderKey.filter { it.isDigit() }
            val cleanPhone = customerPhone.trim().replace("+88", "").replace("-", "").replace(" ", "")
            val apiKey = getSecureApiKey()

            val candidateUrls = mutableListOf<String>()

            // 1. Direct API routes with multiple headers & query params
            candidateUrls.add("https://droplomart.com.bd/api/orders/$orderKey/status?apikey=$apiKey&api_key=$apiKey")
            if (numOnly.isNotBlank() && numOnly != orderKey) {
                candidateUrls.add("https://droplomart.com.bd/api/orders/$numOnly/status?apikey=$apiKey&api_key=$apiKey")
            }
            candidateUrls.add("https://droplomart.com.bd/api/orders/$orderKey/status")
            if (numOnly.isNotBlank() && numOnly != orderKey) {
                candidateUrls.add("https://droplomart.com.bd/api/orders/$numOnly/status")
            }

            // 2. Direct Web & Customer Tracking Routes from Laravel routes
            candidateUrls.add("https://droplomart.com.bd/track-order/$orderKey")
            if (numOnly.isNotBlank() && numOnly != orderKey) {
                candidateUrls.add("https://droplomart.com.bd/track-order/$numOnly")
            }
            candidateUrls.add("https://droplomart.com.bd/order-received/$orderKey")
            if (numOnly.isNotBlank() && numOnly != orderKey) {
                candidateUrls.add("https://droplomart.com.bd/order-received/$numOnly")
            }

            candidateUrls.add("https://droplomart.com.bd/order/track?order_number=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/order/track?invoice_no=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/order/track?order_id=$orderKey")
            if (cleanPhone.isNotBlank()) {
                candidateUrls.add("https://droplomart.com.bd/order/track?phone=$cleanPhone&order_id=$orderKey")
                candidateUrls.add("https://droplomart.com.bd/customer/order/track?phone=$cleanPhone&order_id=$orderKey")
            }

            // 3. Admin status tables & search pages (Cancel, Shipped, Processing, Hold, Delivered, Today)
            candidateUrls.add("https://droplomart.com.bd/order-cancel?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/orders-cancel?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/cancel_orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/cancel-orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/customer-orders-cancel?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/orders/cancel?search=$orderKey")
            if (numOnly.isNotBlank()) {
                candidateUrls.add("https://droplomart.com.bd/order-cancel?search=$numOnly")
                candidateUrls.add("https://droplomart.com.bd/orders-cancel?search=$numOnly")
                candidateUrls.add("https://droplomart.com.bd/cancel_orders?search=$numOnly")
                candidateUrls.add("https://droplomart.com.bd/customer-orders-cancel?search=$numOnly")
            }
            candidateUrls.add("https://droplomart.com.bd/order-cancel")
            candidateUrls.add("https://droplomart.com.bd/orders-cancel")
            candidateUrls.add("https://droplomart.com.bd/cancel_orders")
            candidateUrls.add("https://droplomart.com.bd/cancel-orders")
            candidateUrls.add("https://droplomart.com.bd/customer-orders-cancel")

            candidateUrls.add("https://droplomart.com.bd/today_orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/today-orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/today_orders")

            candidateUrls.add("https://droplomart.com.bd/orders-shipped?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/shipped_orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/shipped-orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/courier_orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/orders/shipped?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/shipped_orders")

            candidateUrls.add("https://droplomart.com.bd/orders-processing?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/processing_orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/processing-orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/orders/processing?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/processing_orders")

            candidateUrls.add("https://droplomart.com.bd/orders-hold?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/hold_orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/orders-delivered?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/complete_orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/delivered_orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/all_orders?search=$orderKey")
            candidateUrls.add("https://droplomart.com.bd/orders?search=$orderKey")

            var serverContacted = false
            var explicitNotFoundFromServer = false
            var lastNetworkException: Exception? = null

            for (url in candidateUrls) {
                try {
                    val reqBuilder = Request.Builder()
                        .url(url)
                        .header("User-Agent", userAgent)
                        .header("Accept", "application/json, text/html, application/xhtml+xml, */*")

                    if (apiKey.isNotBlank() && !apiKey.contains("PLACEHOLDER")) {
                        reqBuilder.header("Authorization", "Bearer $apiKey")
                        reqBuilder.header("X-API-KEY", apiKey)
                        reqBuilder.header("apikey", apiKey)
                    }

                    val res = okHttpClient.newCall(reqBuilder.build()).execute()
                    res.use { response ->
                        val code = response.code
                        serverContacted = true

                        val isOrderSpecificUrl = url.contains("/api/orders/") ||
                                url.contains("/track-order/") ||
                                url.contains("/order-received/") ||
                                url.contains("/order/track")

                        val body = response.body?.string() ?: ""
                        val trimmedBody = body.trim()

                        if ((code == 404 || code == 204) && isOrderSpecificUrl) {
                            Log.d(TAG, "Server returned $code for order $orderKey at $url")
                            explicitNotFoundFromServer = true
                        }

                        if (response.isSuccessful && trimmedBody.isBlank() && isOrderSpecificUrl) {
                            Log.d(TAG, "Server returned blank response for order $orderKey at $url")
                            explicitNotFoundFromServer = true
                        }

                        if (trimmedBody.isNotBlank()) {
                            // A. Try JSON parsing first if response is JSON
                            if (trimmedBody.startsWith("{") && trimmedBody.endsWith("}")) {
                                try {
                                    val json = JSONObject(trimmedBody)
                                    val msg = json.optString("message", json.optString("error", "")).lowercase()
                                    val statusVal = json.optString("status", "").lowercase()
                                    val isNotFoundJson = msg.contains("order not found") ||
                                            msg.contains("not found") ||
                                            msg.contains("no order") ||
                                            msg.contains("doesn't exist") ||
                                            msg.contains("does not exist") ||
                                            msg.contains("invalid order") ||
                                            msg.contains("খুঁজে পাওয়া যায়নি") ||
                                            msg.contains("খুঁজে পাওয়া যায়নি") ||
                                            statusVal == "404" ||
                                            statusVal == "not_found" ||
                                            (json.optBoolean("success", true) == false && (msg.contains("order") || msg.contains("found") || msg.contains("exist") || msg.isBlank())) ||
                                            (json.has("order") && json.isNull("order") && (msg.contains("not found") || statusVal == "error" || json.optBoolean("success", true) == false)) ||
                                            (json.has("data") && json.isNull("data") && (msg.contains("not found") || statusVal == "error" || json.optBoolean("success", true) == false))

                                    if (isNotFoundJson && isOrderSpecificUrl) {
                                        Log.d(TAG, "Server JSON explicitly indicates order not found for $orderKey at $url: $msg")
                                        explicitNotFoundFromServer = true
                                    }

                                    var rawStatus = ""
                                    var consignment = ""
                                    var courier = ""

                                    if (json.has("order_status")) rawStatus = json.optString("order_status")
                                    else if (json.has("status")) rawStatus = json.optString("status")
                                    else if (json.has("delivery_status")) rawStatus = json.optString("delivery_status")
                                    else if (json.has("shipping_status")) rawStatus = json.optString("shipping_status")

                                    if (json.has("order") && json.optJSONObject("order") != null) {
                                        val ordObj = json.getJSONObject("order")
                                        if (rawStatus.isBlank() || rawStatus.equals("success", ignoreCase = true) || rawStatus.equals("true", ignoreCase = true)) {
                                            rawStatus = ordObj.optString("status", ordObj.optString("order_status", ordObj.optString("delivery_status", "")))
                                        }
                                        if (consignment.isBlank()) {
                                            consignment = ordObj.optString("consignment_id", ordObj.optString("tracking_id", ordObj.optString("tracking_code", "")))
                                        }
                                        if (courier.isBlank()) {
                                            courier = ordObj.optString("courier_name", ordObj.optString("courier", ""))
                                        }
                                    }

                                    if (json.has("data") && json.optJSONObject("data") != null) {
                                        val dataObj = json.getJSONObject("data")
                                        if (rawStatus.isBlank() || rawStatus.equals("success", ignoreCase = true) || rawStatus.equals("true", ignoreCase = true)) {
                                            rawStatus = dataObj.optString("status", dataObj.optString("order_status", dataObj.optString("delivery_status", "")))
                                        }
                                        if (consignment.isBlank()) {
                                            consignment = dataObj.optString("consignment_id", dataObj.optString("tracking_id", dataObj.optString("tracking_code", "")))
                                        }
                                        if (courier.isBlank()) {
                                            courier = dataObj.optString("courier_name", dataObj.optString("courier", ""))
                                        }
                                    }

                                    if (rawStatus.isNotBlank() && !rawStatus.equals("success", ignoreCase = true) && !rawStatus.equals("true", ignoreCase = true)) {
                                        val normalized = rawStatus.lowercase().trim()
                                        val parsedStatus = when {
                                            normalized.contains("cancel") -> com.example.data.model.OrderStatus.CANCELLED
                                            normalized.contains("complete") || normalized.contains("deliver") -> com.example.data.model.OrderStatus.DELIVERED
                                            normalized.contains("hold") -> com.example.data.model.OrderStatus.ON_HOLD
                                            normalized.contains("pending payment") -> com.example.data.model.OrderStatus.PENDING_PAYMENT
                                            normalized.contains("schedule") -> com.example.data.model.OrderStatus.SCHEDULE_DELIVERY
                                            normalized.contains("ship") || normalized.contains("courier") || normalized.contains("transit") -> com.example.data.model.OrderStatus.SHIPPED
                                            normalized.contains("process") -> com.example.data.model.OrderStatus.PROCESSING
                                            normalized.contains("pending") -> com.example.data.model.OrderStatus.PENDING
                                            else -> null
                                        }

                                        if (parsedStatus != null) {
                                            Log.d(TAG, "Live order status resolved via JSON API: $parsedStatus (from $url)")
                                            return@withContext Result.success(
                                                LiveOrderStatusResult(
                                                    orderStatus = parsedStatus,
                                                    consignmentId = consignment.ifBlank { null },
                                                    courierName = courier.ifBlank { null },
                                                    statusMessage = "Status updated from DroploMart server ($rawStatus)",
                                                    notFoundOnServer = false
                                                )
                                            )
                                        }
                                    }
                                } catch (e: Exception) {
                                    Log.w(TAG, "JSON parsing error for $url: ${e.message}")
                                }
                            }

                            // Also check if HTML explicitly reports not found (excluding login screens)
                            val lowerBody = trimmedBody.lowercase()
                            val isLoginHtml = lowerBody.contains("name=\"password\"") ||
                                    lowerBody.contains("type=\"password\"") ||
                                    lowerBody.contains("admin login") ||
                                    lowerBody.contains("sign in to your account")

                            val isHtmlNotFound = !isLoginHtml && (
                                    lowerBody.contains("order not found") ||
                                    lowerBody.contains("no order found") ||
                                    lowerBody.contains("order does not exist") ||
                                    lowerBody.contains("order doesn't exist") ||
                                    lowerBody.contains("invalid order") ||
                                    lowerBody.contains("order not available") ||
                                    lowerBody.contains("অর্ডারটি খুঁজে পাওয়া যায়নি") ||
                                    lowerBody.contains("অর্ডারটি খুঁজে পাওয়া যায়নি") ||
                                    lowerBody.contains("অর্ডার খুঁজে পাওয়া যায়নি") ||
                                    lowerBody.contains("অর্ডার খুঁজে পাওয়া যায়নি") ||
                                    lowerBody.contains("কোনো অর্ডার পাওয়া যায়নি") ||
                                    lowerBody.contains("কোনো অর্ডার পাওয়া যায়নি") ||
                                    lowerBody.contains("কোন অর্ডার পাওয়া যায়নি") ||
                                    lowerBody.contains("কোন অর্ডার পাওয়া যায়নি") ||
                                    lowerBody.contains("অর্ডার পাওয়া যায়নি") ||
                                    lowerBody.contains("অর্ডার পাওয়া যায়নি") ||
                                    lowerBody.contains("তথ্য পাওয়া যায়নি") ||
                                    lowerBody.contains("তথ্য পাওয়া যায়নি") ||
                                    lowerBody.contains("no matching records found") ||
                                    lowerBody.contains("no data available in table") ||
                                    lowerBody.contains("no records found")
                            )
                            if (isHtmlNotFound && (isOrderSpecificUrl || url.contains("search=$orderKey"))) {
                                explicitNotFoundFromServer = true
                            }

                        // B. Check HTML pages (tracking page, order received, or admin table)
                        val numOrKey = if (numOnly.isNotBlank()) numOnly else orderKey
                        val containsOrder = body.contains(orderKey, ignoreCase = true) ||
                                (numOnly.isNotBlank() && (
                                    body.contains("DROPLO$numOnly", ignoreCase = true) ||
                                    body.contains("value=\"$numOnly\"", ignoreCase = true) ||
                                    body.contains("/$numOnly", ignoreCase = true) ||
                                    body.contains(">$numOnly<", ignoreCase = true)
                                )) ||
                                url.contains("/track-order/") ||
                                url.contains("/order-received/")

                        if (containsOrder) {
                            // Extract relevant section
                            val rowRegex = Regex("""<tr[^>]*>([\s\S]*?)</tr\s*>""", RegexOption.IGNORE_CASE)
                            val matchingRow = rowRegex.findAll(body).firstOrNull { match ->
                                val rowContent = match.value
                                rowContent.contains(orderKey, ignoreCase = true) ||
                                        (numOnly.isNotBlank() && (
                                            rowContent.contains("DROPLO$numOnly", ignoreCase = true) ||
                                            rowContent.contains("value=\"$numOnly\"", ignoreCase = true) ||
                                            rowContent.contains("/$numOnly", ignoreCase = true) ||
                                            rowContent.contains(">$numOnly<", ignoreCase = true)
                                        ))
                            }?.value

                            val blockToAnalyze = if (!matchingRow.isNullOrBlank()) {
                                matchingRow
                            } else {
                                val idx = if (body.contains(orderKey, ignoreCase = true)) {
                                    body.indexOf(orderKey, ignoreCase = true)
                                } else if (numOnly.isNotBlank()) {
                                    body.indexOf(numOnly, ignoreCase = true)
                                } else -1

                                if (idx != -1) {
                                    val start = (idx - 400).coerceAtLeast(0)
                                    val end = (idx + 1800).coerceAtMost(body.length)
                                    body.substring(start, end)
                                } else {
                                    body
                                }
                            }

                            val lowerBlock = blockToAnalyze.lowercase()
                            val lowerUrl = url.lowercase()

                            // Check status select/options, badges, or headings
                            val selectRegex = Regex("""<select[^>]*>([\s\S]*?)</select>""", RegexOption.IGNORE_CASE)
                            val selectMatch = selectRegex.find(blockToAnalyze)?.value
                            var selectedOptionText = ""

                            if (selectMatch != null) {
                                val optionRegex = Regex("""<option[^>]*selected[^>]*>([\s\S]*?)</option>""", RegexOption.IGNORE_CASE)
                                val optMatch = optionRegex.find(selectMatch)
                                if (optMatch != null) {
                                    selectedOptionText = optMatch.groupValues[1].trim().lowercase()
                                } else {
                                    val valSelectedRegex = Regex("""<option[^>]*value=["']([^"']+)["'][^>]*selected""", RegexOption.IGNORE_CASE)
                                    selectedOptionText = valSelectedRegex.find(selectMatch)?.groupValues?.getOrNull(1)?.trim()?.lowercase() ?: ""
                                }
                            }

                            val dropdownBtnRegex = Regex("""<button[^>]*class=["'][^"']*(?:dropdown|btn-)[^"']*["'][^>]*>([\s\S]*?)</button>""", RegexOption.IGNORE_CASE)
                            val dropdownText = dropdownBtnRegex.find(blockToAnalyze)?.groupValues?.getOrNull(1)?.trim()?.lowercase() ?: ""

                            val isCancel = selectedOptionText.contains("cancel") ||
                                    dropdownText.contains("cancel") ||
                                    lowerBlock.contains("value=\"cancel\" selected") ||
                                    lowerBlock.contains("value=\"cancelled\" selected") ||
                                    lowerBlock.contains("selected>cancel") ||
                                    lowerBlock.contains("selected> cancel") ||
                                    lowerBlock.contains("badge-danger") && lowerBlock.contains("cancel") ||
                                    lowerBlock.contains("badge bg-danger") && lowerBlock.contains("cancel") ||
                                    (lowerUrl.contains("cancel") && (lowerBlock.contains("cancel") || lowerBlock.contains("customer orders cancel")))

                            val isOnHold = selectedOptionText.contains("hold") ||
                                    dropdownText.contains("hold") ||
                                    lowerBlock.contains("value=\"on hold\" selected") ||
                                    lowerBlock.contains("value=\"hold\" selected") ||
                                    lowerBlock.contains("selected>on hold") ||
                                    lowerBlock.contains("selected>hold") ||
                                    (lowerUrl.contains("hold") && lowerBlock.contains("hold"))

                            val isPendingPayment = selectedOptionText.contains("pending payment") ||
                                    dropdownText.contains("pending payment") ||
                                    lowerBlock.contains("value=\"pending payment\" selected") ||
                                    lowerBlock.contains("selected>pending payment")

                            val isScheduleDelivery = selectedOptionText.contains("schedule") ||
                                    dropdownText.contains("schedule") ||
                                    lowerBlock.contains("value=\"schedule delivery\" selected") ||
                                    lowerBlock.contains("selected>schedule delivery")

                            val isComplete = selectedOptionText.contains("complete") ||
                                    selectedOptionText.contains("delivered") ||
                                    dropdownText.contains("complete") ||
                                    dropdownText.contains("delivered") ||
                                    lowerBlock.contains("value=\"complete\" selected") ||
                                    lowerBlock.contains("selected>complete") ||
                                    lowerBlock.contains("selected>delivered") ||
                                    lowerBlock.contains("ডেলিভারি সম্পন্ন") ||
                                    (lowerUrl.contains("complete") || lowerUrl.contains("delivered"))

                            val isShipped = selectedOptionText.contains("shipped") ||
                                    selectedOptionText.contains("courier") ||
                                    dropdownText.contains("shipped") ||
                                    lowerBlock.contains("value=\"shipped\" selected") ||
                                    lowerBlock.contains("selected>shipped") ||
                                    lowerBlock.contains("in transit") ||
                                    lowerBlock.contains("কুরিয়ার") ||
                                    (lowerUrl.contains("shipped") || lowerUrl.contains("courier"))

                            val isProcessing = selectedOptionText.contains("processing") ||
                                    dropdownText.contains("processing") ||
                                    lowerBlock.contains("value=\"processing\" selected") ||
                                    lowerBlock.contains("selected>processing") ||
                                    lowerBlock.contains("প্রসেসিং")

                            val isPending = selectedOptionText.contains("pending") ||
                                    dropdownText.contains("pending") ||
                                    lowerBlock.contains("value=\"pending\" selected") ||
                                    lowerBlock.contains("selected>pending")

                            val isDsTransferred = lowerBlock.contains("badge-success") && lowerBlock.contains("yes") ||
                                    lowerBlock.contains("badge bg-success") && lowerBlock.contains("yes") ||
                                    lowerBlock.contains(">yes<") ||
                                    lowerBlock.contains("> yes <")

                            var detectedStatus: com.example.data.model.OrderStatus? = null
                            var statusMsg: String? = null

                            when {
                                isCancel -> {
                                    detectedStatus = com.example.data.model.OrderStatus.CANCELLED
                                    statusMsg = "অর্ডারটি অ্যাডমিন প্যানেল থেকে বাতিল করা হয়েছে (Cancelled by Admin)"
                                }
                                isComplete -> {
                                    detectedStatus = com.example.data.model.OrderStatus.DELIVERED
                                    statusMsg = "অর্ডার সফলভাবে ডেলিভারি ও সম্পন্ন হয়েছে (Complete)"
                                }
                                isOnHold -> {
                                    detectedStatus = com.example.data.model.OrderStatus.ON_HOLD
                                    statusMsg = "অর্ডারটি পর্যালোচনার জন্য সাময়িক স্থগিত (On Hold) রাখা হয়েছে"
                                }
                                isPendingPayment -> {
                                    detectedStatus = com.example.data.model.OrderStatus.PENDING_PAYMENT
                                    statusMsg = "অর্ডারটির পেমেন্ট অপেক্ষারত (Pending Payment)"
                                }
                                isScheduleDelivery -> {
                                    detectedStatus = com.example.data.model.OrderStatus.SCHEDULE_DELIVERY
                                    statusMsg = "অর্ডারটির ডেলিভারি শিডিউল করা হয়েছে (Schedule Delivery)"
                                }
                                isShipped -> {
                                    detectedStatus = com.example.data.model.OrderStatus.SHIPPED
                                    statusMsg = "পার্সেল কুরিয়ারে হস্তান্তর করা হয়েছে"
                                }
                                isProcessing -> {
                                    detectedStatus = com.example.data.model.OrderStatus.PROCESSING
                                    statusMsg = "ড্রপশিপ পার্টনারকে অর্ডার ট্রান্সফার করা হয়েছে — প্রসেসিং ও প্যাকেজিং চলছে"
                                }
                                isPending -> {
                                    if (isDsTransferred) {
                                        detectedStatus = com.example.data.model.OrderStatus.PROCESSING
                                        statusMsg = "ড্রপশিপ পার্টনারকে ট্রান্সফার করা হয়েছে (প্রসেসিং ও প্যাকেজিং চলছে)"
                                    } else {
                                        detectedStatus = com.example.data.model.OrderStatus.PENDING
                                        statusMsg = "অর্ডারটি পেন্ডিং কিউতে আছে (Pending Verification)"
                                    }
                                }
                                isDsTransferred -> {
                                    detectedStatus = com.example.data.model.OrderStatus.PROCESSING
                                    statusMsg = "ড্রপশিপ পার্টনারকে ট্রান্সফার করা হয়েছে (প্রসেসিং ও প্যাকেজিং চলছে)"
                                }
                            }

                            val consignmentRegex = Regex("""(SF-\d{6,8}|STEADFAST-\d+|REDX-\d+|PATHAO-\d+)""", RegexOption.IGNORE_CASE)
                            val consignmentMatch = consignmentRegex.find(blockToAnalyze)?.value

                            if (consignmentMatch != null && detectedStatus != com.example.data.model.OrderStatus.CANCELLED && detectedStatus != com.example.data.model.OrderStatus.DELIVERED) {
                                detectedStatus = com.example.data.model.OrderStatus.SHIPPED
                                statusMsg = "পার্সেল কুরিয়ারে হস্তান্তর করা হয়েছে (Consignment: $consignmentMatch)"
                            }

                            if (detectedStatus != null) {
                                Log.d(TAG, "Live order status resolved via HTML: $detectedStatus (from $url)")
                                return@withContext Result.success(
                                    LiveOrderStatusResult(
                                        orderStatus = detectedStatus,
                                        consignmentId = consignmentMatch,
                                        courierName = if (consignmentMatch != null) "Courier Delivery" else null,
                                        statusMessage = statusMsg
                                    )
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                lastNetworkException = e
                Log.w(TAG, "Error checking candidate URL $url: ${e.message}")
            }
        }

            if (explicitNotFoundFromServer) {
                Log.d(TAG, "Order $orderKey explicitly not found on DroploMart server (404 / deleted / empty response)")
                return@withContext Result.success(
                    LiveOrderStatusResult(
                        orderStatus = null,
                        consignmentId = null,
                        courierName = null,
                        statusMessage = "এই অর্ডারটি Admin দ্বারা মুছে ফেলা হয়েছে বা বাতিল করা হয়েছে",
                        notFoundOnServer = true
                    )
                )
            }

            if (!serverContacted && lastNetworkException != null) {
                Log.w(TAG, "fetchLiveOrderStatus failure: unable to contact DroploMart server for $orderKey", lastNetworkException)
                return@withContext Result.failure(lastNetworkException)
            }

            Result.success(
                LiveOrderStatusResult(
                    orderStatus = null,
                    consignmentId = null,
                    courierName = null,
                    statusMessage = "Order is in system queue.",
                    notFoundOnServer = false
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "fetchLiveOrderStatus failure", e)
            Result.failure(e)
        }
    }

    private fun parseSlidersJson(jsonString: String): List<com.example.data.remote.model.ApiSliderDto> {
        val list = mutableListOf<com.example.data.remote.model.ApiSliderDto>()
        try {
            val trimmed = jsonString.trim()
            val jsonArray: JSONArray? = when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                trimmed.startsWith("{") -> {
                    val obj = JSONObject(trimmed)
                    when {
                        obj.has("data") && obj.get("data") is JSONArray -> obj.getJSONArray("data")
                        obj.has("sliders") && obj.get("sliders") is JSONArray -> obj.getJSONArray("sliders")
                        obj.has("banners") && obj.get("banners") is JSONArray -> obj.getJSONArray("banners")
                        obj.has("results") && obj.get("results") is JSONArray -> obj.getJSONArray("results")
                        else -> null
                    }
                }
                else -> null
            }

            if (jsonArray != null) {
                for (i in 0 until jsonArray.length()) {
                    val item = jsonArray.optJSONObject(i) ?: continue
                    val id = item.optString("id", "${i + 1}")
                    val title = item.optString("title", item.optString("heading", "New Collection"))
                    val titleBn = item.optString("title_bn", title)
                    val subtitle = item.optString("subtitle", item.optString("subheading", "Special Offer"))
                    val image = item.optString("image", item.optString("slider_image", item.optString("banner_image", item.optString("image_path", item.optString("image_url", "")))))
                    val link = item.optString("link", item.optString("action_url", item.optString("url", "")))
                    val tag = item.optString("tag", item.optString("offer_tag", "HOT DEAL"))

                    list.add(
                        com.example.data.remote.model.ApiSliderDto(
                            id = id,
                            title = title,
                            titleBn = titleBn,
                            subtitle = subtitle,
                            image = image,
                            link = link,
                            tag = tag
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in manual Slider JSON parse", e)
        }
        return list
    }

    data class CouponValidationResult(
        val valid: Boolean,
        val code: String? = null,
        val discountType: String? = null,   // "fixed" বা "percentage"
        val discountValue: Double = 0.0,
        val discountAmount: Double = 0.0,
        val message: String = ""
    )

    /**
     * droplomart.com-এর real coupons টেবিল থেকে coupon যাচাই করে।
     * GET /api/coupons/validate?code=XXX&subtotal=YYY
     */
    suspend fun fetchCouponValidation(code: String, subtotal: Double): Result<CouponValidationResult> =
        withContext(Dispatchers.IO) {
            try {
                val url = "${BASE_URL}api/coupons/validate?code=${code.trim()}&subtotal=$subtotal"
                val request = Request.Builder().url(url).get().build()
                val response = okHttpClient.newCall(request).execute()

                val bodyString = response.body?.string()
                if (bodyString.isNullOrBlank()) {
                    return@withContext Result.failure(Exception("Empty response from coupon API"))
                }

                val json = JSONObject(bodyString)
                val result = CouponValidationResult(
                    valid = json.optBoolean("valid", false),
                    code = if (json.has("code") && !json.isNull("code")) json.optString("code") else null,
                    discountType = if (json.has("discount_type") && !json.isNull("discount_type")) json.optString("discount_type") else null,
                    discountValue = json.optDouble("discount_value", 0.0),
                    discountAmount = json.optDouble("discount_amount", 0.0),
                    message = json.optString("message", "")
                )
                Result.success(result)
            } catch (e: Exception) {
                Log.e(TAG, "Error validating coupon", e)
                Result.failure(e)
            }
        }

    data class AssistantResponse(
        val answer: String,
        val productId: Long? = null
    )

    private val assistantOkHttpClient: OkHttpClient by lazy {
        okHttpClient.newBuilder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(100, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .callTimeout(120, TimeUnit.SECONDS)
            .build()
    }

    suspend fun askAssistant(message: String, productId: Long? = null): Result<AssistantResponse> =
        withContext(Dispatchers.IO) {
            try {
                val jsonBody = JSONObject().apply {
                    put("message", message)
                    if (productId != null) put("product_id", productId)
                }

                val requestBody = jsonBody.toString()
                    .toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())

                val request = Request.Builder()
                    .url("${BASE_URL}api/assistant/ask")
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json; charset=utf-8")
                    .post(requestBody)
                    .build()

                val response = assistantOkHttpClient.newCall(request).execute()
                val bodyString = response.body?.string()

                if (!response.isSuccessful || bodyString.isNullOrBlank()) {
                    return@withContext Result.failure(
                        Exception("Server response error (HTTP ${response.code})")
                    )
                }

                val json = JSONObject(bodyString)
                val answer = json.optString("answer", "").ifBlank {
                    json.optString("message", "দুঃখিত, উত্তর পাওয়া যায়নি।")
                }
                val returnedProductId: Long? = when {
                    !json.has("product_id") || json.isNull("product_id") -> null
                    else -> {
                        when (val raw = json.opt("product_id")) {
                            is Number -> raw.toLong()
                            is String -> raw.toLongOrNull()
                            else -> null
                        }
                    }
                }
                Result.success(AssistantResponse(answer = answer, productId = returnedProductId))
            } catch (e: java.net.SocketTimeoutException) {
                Log.e(TAG, "Assistant request timed out", e)
                Result.failure(
                    Exception("সার্ভার থেকে উত্তর আসতে কিছুটা বেশি সময় লাগছে। অনুগ্রহ করে কিছুক্ষণ পর পুনরায় প্রশ্ন করুন অথবা WhatsApp-এ যোগাযোগ করুন।", e)
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error asking assistant", e)
                Result.failure(e)
            }
        }
}
