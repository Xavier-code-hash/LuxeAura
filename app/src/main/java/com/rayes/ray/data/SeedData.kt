package com.rayes.ray.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rayes.ray.models.Product

/**
 * Handles loading seed catalog of women's fashion products from JSON.
 * Used as fallback when network scraping is unavailable.
 */
object SeedData {

    fun getProducts(context: Context): List<Product> {
        return try {
            val jsonString = context.assets.open("seed_products.json").bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<Product>>() {}.type
            val products: List<Product> = Gson().fromJson(jsonString, type)
            val now = System.currentTimeMillis()
            products.map { 
                it.copy(
                    price = com.rayes.ray.utils.ProductUtils.normalizePrice(it.price),
                    lastUpdated = now
                ) 
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
