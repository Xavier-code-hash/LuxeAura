package com.rayes.ray.data.api

import com.rayes.ray.BuildConfig
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface AmazonApiService {
    @GET("search")
    suspend fun searchProducts(
        @Query("keywords") query: String,
        @Query("marketplace") marketplace: String = "US",
        @Header("X-RapidAPI-Key") apiKey: String = BuildConfig.RAPID_API_KEY,
        @Header("X-RapidAPI-Host") host: String = "amazon-price1.p.rapidapi.com"
    ): Response<AmazonSearchResponse>
}

data class AmazonSearchResponse(
    val result: List<AmazonProduct>?
)

data class AmazonProduct(
    val ASIN: String,
    val title: String,
    val price: String?,
    val imageUrl: String?,
    val detailPageURL: String?,
    val rating: String?,
    val totalReviews: String?
)
