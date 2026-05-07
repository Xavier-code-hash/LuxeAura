package com.rayes.ray.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.rayes.ray.models.Product
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class RecommendationViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference()
    
    private val _recommendedProducts = MutableStateFlow<List<Product>>(emptyList())
    val recommendedProducts: StateFlow<List<Product>> = _recommendedProducts.asStateFlow()

    fun fetchRecommendations() {
        val uid = auth.currentUser?.uid ?: return
        
        viewModelScope.launch {
            // Logic: Get user preferences, views, and wishlist from RTD
            // Then find products that match those tags/categories.
            
            val prefsRef = database.child("users").child(uid).child("preferences")
            val wishlistRef = database.child("users").child(uid).child("wishlist")
            
            // For now, simple recommendation based on style preference
            prefsRef.child("style").get().addOnSuccessListener { snapshot ->
                val preferredStyle = snapshot.getValue(String::class.java) ?: "minimal"
                
                database.child("products").orderByChild("style").equalTo(preferredStyle)
                    .limitToFirst(10)
                    .get().addOnSuccessListener { productSnapshot ->
                        val products = productSnapshot.children.mapNotNull { it.getValue(Product::class.java) }
                        _recommendedProducts.value = products
                    }
            }
        }
    }
}
