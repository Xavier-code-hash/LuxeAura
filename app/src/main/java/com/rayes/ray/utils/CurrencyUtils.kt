package com.rayes.ray.utils

import java.text.NumberFormat
import java.util.Locale


object CurrencyUtils {
    fun formatKsh(amount: Double): String {
        val formatter = NumberFormat.getInstance(Locale("en", "KE"))
        formatter.maximumFractionDigits = 0
        return "KSh ${formatter.format(amount)}"
    }
}

fun Double.toKsh(): String = CurrencyUtils.formatKsh(this)
