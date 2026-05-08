package com.rayes.ray.utils

import java.text.NumberFormat
import java.util.Locale


object CurrencyUtils {
    private val kshFormatter = NumberFormat.getCurrencyInstance(Locale("en", "KE")).apply {
        
        
    }

    fun formatKsh(amount: Double): String {
        val formatter = NumberFormat.getInstance(Locale("en", "KE"))
        return "KSh ${formatter.format(amount.toLong())}"
    }
}

fun Double.toKsh(): String = CurrencyUtils.formatKsh(this)
