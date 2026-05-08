package com.rayes.ray.data.api

import com.rayes.ray.BuildConfig
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface AmazonApiService {
    @GET("search")
    suspend fun searchProducts(
        @Query("query") query: String,
        @Query("country") country: String = "US",
        @Query("category_id") categoryId: String = "aps",
        @Header("X-RapidAPI-Key") apiKey: String = BuildConfig.RAPID_API_KEY,
        @Header("X-RapidAPI-Host") host: String = "real-time-amazon-data.p.rapidapi.com"
    ): Response<AmazonSearchResponse>
}

data class AmazonSearchResponse(
    val data: AmazonSearchData?
)

data class AmazonSearchData(
    val products: List<AmazonProduct>?
)

data class AmazonProduct(
    val asin: String,
    val product_title: String,
    val product_price: String?,
    val product_photo: String?,
    val product_url: String?,
    val product_star_rating: String?,
    val product_num_ratings: Int?
)
