package com.rayes.ray.data

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.rayes.ray.models.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OrderTrackingViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference("orders")
    
    private val _orderStatus = MutableStateFlow<String>("Processing")
    val orderStatus: StateFlow<String> = _orderStatus.asStateFlow()

    fun trackOrder(orderId: String) {
        database.child(orderId).child("deliveryStatus")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    _orderStatus.value = snapshot.getValue(String::class.java) ?: "Processing"
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })
    }
}
