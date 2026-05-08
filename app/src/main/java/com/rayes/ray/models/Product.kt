package com.rayes.ray.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
@Entity(tableName = "products")
data class Product(
    @PrimaryKey
    var id: String = "",
    var name: String = "",
    var category: String = "",
    var price: Double = 0.0,
    var material: String = "",
    var description: String = "",
    var mainImageUrl: String = "",
    var rating: Double = 0.0,
    var reviewCount: Int = 0,
    var lastUpdated: Long = 0L,
    
    
    var qualityScore: Int = 100, 
    var normalizedMaterial: String = "", 
    var isVerified: Boolean = false, 
    var sourceUrl: String = "", 
    
    
    var occasion: String = "", 
    var sustainabilityRating: Int = 0, 
    var videoUrl: String? = null 
)

@Entity(tableName = "products_fts")
@androidx.room.Fts4(contentEntity = Product::class)
data class ProductFts(
    val name: String,
    val description: String,
    val material: String,
    val category: String,
    val occasion: String
)

@IgnoreExtraProperties
@Entity(
    tableName = "variations",
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("productId")]
)
data class Variation(
    @PrimaryKey
    var id: String = "",
    var productId: String = "",
    var type: String = "", 
    var value: String = "",
    var imageUrl: String = ""
)
