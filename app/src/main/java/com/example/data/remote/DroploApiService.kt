package com.example.data.remote

import com.example.data.remote.model.ApiCategoryDto
import com.example.data.remote.model.ApiProductDto
import com.example.data.remote.model.ApiSliderDto
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface DroploApiService {

    /**
     * Fetches products directly from external REST API endpoint:
     * https://droplomart.com.bd/api/products
     */
    @GET("api/products")
    suspend fun getProductsRaw(
        @Header("Authorization") authHeader: String? = null,
        @Header("X-API-KEY") apiKeyHeader: String? = null,
        @Query("limit") limit: Int = 100
    ): Response<ResponseBody>

    @GET("api/products")
    suspend fun getProductsList(
        @Header("Authorization") authHeader: String? = null,
        @Header("X-API-KEY") apiKeyHeader: String? = null
    ): Response<List<ApiProductDto>>

    /**
     * Categories from Laravel routes:
     * Route::get('/get/all/category', [FrontendController::class, 'getAllCategory']);
     * Route::get('/get/categories', [FrontendController::class, 'categories']);
     */
    @GET("api/get/all/category")
    suspend fun getAllCategoriesRaw(): Response<ResponseBody>

    @GET("api/get/categories")
    suspend fun getCategoriesRaw(): Response<ResponseBody>

    /**
     * Sliders from Laravel route:
     * Route::get('/sliders', ...);
     */
    @GET("api/sliders")
    suspend fun getSlidersRaw(): Response<ResponseBody>

    @GET("api/banners")
    suspend fun getBannersRaw(): Response<ResponseBody>

    /**
     * Product Sections from Laravel routes:
     * Route::get('/hot/products', ...);
     * Route::get('/feature/products', ...);
     * Route::get('/discount/products', ...);
     * Route::get('/new-arrival/products', ...);
     */
    @GET("api/hot/products")
    suspend fun getHotProductsRaw(): Response<ResponseBody>

    @GET("api/feature/products")
    suspend fun getFeatureProductsRaw(): Response<ResponseBody>

    @GET("api/discount/products")
    suspend fun getDiscountProductsRaw(): Response<ResponseBody>

    @GET("api/new-arrival/products")
    suspend fun getNewArrivalProductsRaw(): Response<ResponseBody>
}

