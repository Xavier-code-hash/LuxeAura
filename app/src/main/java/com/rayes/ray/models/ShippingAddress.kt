package com.rayes.ray.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shipping_addresses")
data class ShippingAddress(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String = "",
    val fullName: String = "",
    val phoneNumber: String = "",
    val addressLine: String = "",
    val city: String = "",
    val isDefault: Boolean = false
)
