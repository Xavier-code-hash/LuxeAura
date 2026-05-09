package com.rayes.ray.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rayes.ray.models.CartItem

class Converters {
    @TypeConverter
    fun fromCartItemList(value: List<CartItem>?): String {
        return Gson().toJson(value ?: emptyList<CartItem>())
    }

    @TypeConverter
    fun toCartItemList(value: String?): List<CartItem> {
        if (value == null) return emptyList()
        val type = object : TypeToken<List<CartItem>>() {}.type
        return Gson().fromJson(value, type) ?: emptyList()
    }
}
