package com.rayes.ray.data

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.rayes.ray.models.UserPreferences

class OnboardingViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference("users")

    fun savePreferences(preferences: UserPreferences, onComplete: () -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        
        // Save to Realtime Database
        database.child(uid).child("preferences").setValue(preferences)
            .addOnCompleteListener {
                onComplete()
            }
    }
}
