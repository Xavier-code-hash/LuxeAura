package com.rayes.ray.utils

import java.text.NumberFormat
import java.util.Locale

/**
 * Utility for standardized currency formatting across the app.
 */
object CurrencyUtils {
    private val kshFormatter = NumberFormat.getCurrencyInstance(Locale("en", "KE")).apply {
        // Force "KSh" instead of "KES" or other symbols if necessary, 
        // but default KE locale usually handles it well.
    }

    fun formatKsh(amount: Double): String {
        val formatter = NumberFormat.getInstance(Locale("en", "KE"))
        return "KSh ${formatter.format(amount.toLong())}"
    }
}

fun Double.toKsh(): String = CurrencyUtils.formatKsh(this)
