package com.rayes.ray.utils

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.rayes.ray.models.Product

object AnalyticsHelper {
    private var firebaseAnalytics: FirebaseAnalytics? = null

    fun init(context: Context) {
        firebaseAnalytics = FirebaseAnalytics.getInstance(context)
    }

    fun logProductView(product: Product) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, product.id ?: "")
            putString(FirebaseAnalytics.Param.ITEM_NAME, product.name ?: "Unknown")
            putString(FirebaseAnalytics.Param.ITEM_CATEGORY, product.category ?: "Uncategorized")
            putDouble(FirebaseAnalytics.Param.PRICE, product.price ?: 0.0)
        }
        firebaseAnalytics?.logEvent(FirebaseAnalytics.Event.VIEW_ITEM, bundle)
    }

    fun logAddToCart(product: Product) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, product.id ?: "")
            putString(FirebaseAnalytics.Param.ITEM_NAME, product.name ?: "Unknown")
            putDouble(FirebaseAnalytics.Param.PRICE, product.price ?: 0.0)
        }
        firebaseAnalytics?.logEvent(FirebaseAnalytics.Event.ADD_TO_CART, bundle)
    }

    fun logPurchase(orderId: String, total: Double) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.TRANSACTION_ID, orderId)
            putDouble(FirebaseAnalytics.Param.VALUE, total)
            putString(FirebaseAnalytics.Param.CURRENCY, "KSH")
        }
        firebaseAnalytics?.logEvent(FirebaseAnalytics.Event.PURCHASE, bundle)
    }
}
