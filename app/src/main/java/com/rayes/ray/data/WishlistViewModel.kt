package com.rayes.ray.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.rayes.ray.models.Product
import com.rayes.ray.models.WishlistItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WishlistViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference("users")

    private val _wishlistItems = MutableStateFlow<List<WishlistItem>>(emptyList())
    val wishlistItems: StateFlow<List<WishlistItem>> = _wishlistItems.asStateFlow()

    init {
        observeWishlist()
    }

    private fun observeWishlist() {
        val uid = auth.currentUser?.uid ?: return
        database.child(uid).child("wishlist")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val items = snapshot.children.mapNotNull { it.getValue(WishlistItem::class.java) }
                    _wishlistItems.value = items
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    fun toggleWishlist(product: Product) {
        val uid = auth.currentUser?.uid ?: return
        val existing = _wishlistItems.value.find { it.id == product.id }
        
        if (existing != null) {
            database.child(uid).child("wishlist").child(product.id).removeValue()
        } else {
            val item = WishlistItem(
                id = product.id,
                name = product.name,
                price = product.price,
                mainImageUrl = product.mainImageUrl
            )
            database.child(uid).child("wishlist").child(product.id).setValue(item)
        }
    }

    fun removeFromWishlist(item: WishlistItem) {
        val uid = auth.currentUser?.uid ?: return
        database.child(uid).child("wishlist").child(item.id).removeValue()
    }

    fun isWishlisted(productId: String): Flow<Boolean> {
        return wishlistItems.map { list -> list.any { it.id == productId } }
    }
}
