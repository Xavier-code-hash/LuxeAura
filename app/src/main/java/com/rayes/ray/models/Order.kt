package com.rayes.ray.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey
    val orderId: String = "",
    val userId: String = "",
    val phoneNumber: String = "",
    val totalAmount: Double = 0.0,
    val status: String = "Pending", // Pending, Paid, Shipped, Delivered, Cancelled
    val timestamp: Long = System.currentTimeMillis(),
    val items: List<CartItem> = emptyList()
)
