package com.rayes.ray.data

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.rayes.ray.models.User
import com.rayes.ray.navigation.Routes_Home
import com.rayes.ray.navigation.Routes_LogIn
import com.rayes.ray.navigation.Routes_StyleQuiz
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel : ViewModel() {
    private val mAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val rtd = FirebaseDatabase.getInstance().getReference("users")

    private val _userData = MutableStateFlow<User?>(null)
    val userData: StateFlow<User?> = _userData.asStateFlow()

    init {
        
        if (isLoggedin()) {
            fetchUserData(mAuth.currentUser!!.uid)
        }
    }

    fun signup(context: Context, navController: NavHostController, fullName: String, email: String, pass: String, confPass: String) {
        if (fullName.isBlank() || email.isBlank() || pass.isBlank() || confPass.isBlank()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }
        if (pass != confPass) {
            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        mAuth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val uid = mAuth.currentUser!!.uid
                val user = User(fullName, email, uid)
                
                
                rtd.child(uid).setValue(user)
                    .addOnCompleteListener { rtdTask ->
                        if (rtdTask.isSuccessful) {
                            _userData.value = user
                            Toast.makeText(context, "Account created successfully", Toast.LENGTH_SHORT).show()
                            
                            navController.navigate(Routes_StyleQuiz) {
                                popUpTo(0) { inclusive = true }
                            }
                        } else {
                            Toast.makeText(context, "Database error: ${rtdTask.exception?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
            } else {
                Toast.makeText(context, "Signup error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun login(context: Context, navController: NavHostController, email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        mAuth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val uid = mAuth.currentUser!!.uid
                fetchUserData(uid)
                Toast.makeText(context, "Welcome to Aura Fashion!", Toast.LENGTH_SHORT).show()
                navController.navigate(Routes_Home) {
                    popUpTo(0) { inclusive = true }
                }
            } else {
                Toast.makeText(context, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchUserData(uid: String) {
        rtd.child(uid).addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val user = snapshot.getValue(User::class.java)
                _userData.value = user
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                
            }
        })
    }

    fun logout(navController: NavHostController) {
        mAuth.signOut()
        _userData.value = null
        navController.navigate(Routes_LogIn) {
            popUpTo(0) { inclusive = true }
        }
    }
 
    fun isLoggedin(): Boolean {
        return mAuth.currentUser != null
    }

    fun updateProfileImage(imageUrl: String) {
        val uid = mAuth.currentUser?.uid ?: return
        rtd.child(uid).child("profileImageUrl").setValue(imageUrl)
    }
}
