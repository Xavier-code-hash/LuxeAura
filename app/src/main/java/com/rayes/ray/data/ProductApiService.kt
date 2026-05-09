package com.rayes.ray.data

import com.rayes.ray.models.Product
import com.rayes.ray.data.api.AmazonApiService
import com.rayes.ray.data.api.ApiClient
import com.rayes.ray.utils.ProductUtils


object ProductApiService {

    private val amazonApi = ApiClient.amazonRetrofit.create(AmazonApiService::class.java)

    suspend fun searchProductsOnline(query: String): List<Product> {
        return try {
            val focusedQuery = when {
                query.lowercase().contains("women") -> query
                query.lowercase().contains("jewelry") -> "women's jewelry $query"
                query.lowercase().contains("perfume") || query.lowercase().contains("fragrance") -> "luxury $query for women"
                else -> "women's $query fashion"
            }
            
            val response = amazonApi.searchProducts(focusedQuery)
            if (response.isSuccessful) {
                val apiProducts = response.body()?.data?.products ?: emptyList()
                val mappedResults = apiProducts.mapNotNull { amz ->
                    if (ProductUtils.isLikelyMale(amz.product_title)) return@mapNotNull null
                    
                    val priceStr = amz.product_price?.replace("$", "")?.replace(",", "")?.trim()
                    val usdPrice = priceStr?.toDoubleOrNull() ?: 0.0
                    if (usdPrice <= 0.0) return@mapNotNull null
                    
                    val category = ProductUtils.detectCategory(amz.product_title)
                    val finalPrice = ProductUtils.calculateKenyanPrice(usdPrice, category)
                    
                    Product(
                        id = "amz_${amz.asin}",
                        name = amz.product_title,
                        category = category,
                        price = finalPrice,
                        material = "Imported",
                        description = "Amazon Fashion: ${amz.product_title}",
                        mainImageUrl = amz.product_photo ?: "",
                        rating = amz.product_star_rating?.toDoubleOrNull() ?: (4.0 + Math.random()),
                        reviewCount = amz.product_num_ratings ?: (50..1200).random(),
                        lastUpdated = System.currentTimeMillis(),
                        isVerified = false,
                        sourceUrl = amz.product_url ?: ""
                    )
                }.filter { it.mainImageUrl.isNotBlank() }
                
                if (mappedResults.isNotEmpty()) {
                    android.util.Log.d("ProductApi", "Amazon API found ${mappedResults.size} items")
                    return mappedResults
                }
            }
            
            android.util.Log.w("ProductApi", "Amazon API returned no results, falling back to scraper")
            ProductScraperService.scrapeProducts(query)
            
        } catch (e: Exception) {
            android.util.Log.e("ProductApi", "Amazon API Error: ${e.localizedMessage}")
            ProductScraperService.scrapeProducts(query)
        }
    }

    suspend fun fetchFemaleProducts(): List<Product> {
        val categories = listOf(
            "designer jewelry",
            "silk dresses",
            "leather handbags",
            "luxury heels",
            "ladies accessories",
            "women's watches",
            "luxury perfumes"
        )
        return searchProductsOnline(categories.random())
    }
}
