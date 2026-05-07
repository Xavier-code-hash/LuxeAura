package com.rayes.ray.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishlist")
data class WishlistItem(
    @PrimaryKey
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val mainImageUrl: String = "",
    val addedAt: Long = System.currentTimeMillis()
)
