package com.rayes.ray.models

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
class User {
    var fullName = ""
    var email = ""
    var uid = ""
    var profileImageUrl: String = ""
    var preferences: UserPreferences = UserPreferences()
    var wishlist: Map<String, WishlistItem> = emptyMap() 
    var addresses: Map<String, Address> = emptyMap()

    constructor(fullName: String, email: String, uid: String) {
        this.fullName = fullName
        this.email = email
        this.uid = uid
    }

    constructor()
}

data class Address(
    var id: String = "",
    var label: String = "", 
    var street: String = "",
    var city: String = "",
    var phone: String = ""
)
