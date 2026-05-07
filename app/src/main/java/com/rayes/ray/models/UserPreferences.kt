package com.rayes.ray.models

data class UserPreferences(
    var style: String = "",       // "minimal", "bold", "luxury", "casual"
    var sizeRing: String = "",
    var sizeNecklace: String = "",
    var sizeClothes: String = "",
    var budget: String = "",      // "low", "medium", "high"
    var occasion: String = ""     // "daily", "wedding", "party"
)
