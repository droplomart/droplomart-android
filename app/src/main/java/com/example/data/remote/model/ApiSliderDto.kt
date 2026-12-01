package com.example.data.remote.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.net.URLEncoder

@JsonClass(generateAdapter = true)
data class ApiSliderDto(
    @param:Json(name = "id") val id: Any? = null,
    @param:Json(name = "title") val title: String? = null,
    @param:Json(name = "title_bn") val titleBn: String? = null,
    @param:Json(name = "subtitle") val subtitle: String? = null,
    @param:Json(name = "heading") val heading: String? = null,
    @param:Json(name = "subheading") val subheading: String? = null,
    @param:Json(name = "offer_tag") val offerTag: String? = null,
    @param:Json(name = "tag") val tag: String? = null,
    @param:Json(name = "image") val image: String? = null,
    @param:Json(name = "slider_image") val sliderImage: String? = null,
    @param:Json(name = "banner_image") val bannerImage: String? = null,
    @param:Json(name = "image_path") val imagePath: String? = null,
    @param:Json(name = "image_url") val imageUrl: String? = null,
    @param:Json(name = "link") val link: String? = null,
    @param:Json(name = "action_url") val actionUrl: String? = null,
    @param:Json(name = "url") val url: String? = null,
    @param:Json(name = "status") val status: Any? = null
) {
    fun resolveImageUrl(): String {
        val candidateImg = (imageUrl ?: sliderImage ?: bannerImage ?: image ?: imagePath ?: "").trim()
        return when {
            candidateImg.isBlank() -> "https://droplomart.com.bd/product/images/363565557pro_mainRecrsi%20RE-NY060%20200%20Hours%20Bluetooth%20Neckband.jpg"
            candidateImg.startsWith("http://") || candidateImg.startsWith("https://") -> candidateImg
            else -> {
                val cleanPath = candidateImg.removePrefix("/")
                try {
                    val encoded = URLEncoder.encode(cleanPath, "UTF-8").replace("+", "%20").replace("%2F", "/")
                    "https://droplomart.com.bd/$encoded"
                } catch (e: Exception) {
                    "https://droplomart.com.bd/$cleanPath"
                }
            }
        }
    }
}

@JsonClass(generateAdapter = true)
data class ApiSlidersResponse(
    @param:Json(name = "status") val status: String? = null,
    @param:Json(name = "message") val message: String? = null,
    @param:Json(name = "data") val data: List<ApiSliderDto>? = null,
    @param:Json(name = "sliders") val sliders: List<ApiSliderDto>? = null,
    @param:Json(name = "banners") val banners: List<ApiSliderDto>? = null
)
