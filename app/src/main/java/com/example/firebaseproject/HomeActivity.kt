package com.example.firebaseproject

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore

class HomeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = Firebase.firestore
    private lateinit var tvWelcome: TextView
    private lateinit var btnLogout: Button

    companion object {
        private const val TAG = "HomeActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        auth = FirebaseAuth.getInstance()

        tvWelcome = findViewById(R.id.tvWelcome)
        btnLogout = findViewById(R.id.btnLogout)

        loadUserData()

        btnLogout.setOnClickListener {
            logoutUser()
        }
    }

    private fun loadUserData() {
        val currentUser = auth.currentUser
        currentUser?.let { user ->
            // First try to get display name from auth profile
            user.displayName?.let { displayName ->
                if (displayName.isNotEmpty()) {
                    tvWelcome.text = "Welcome, $displayName!"
                    return
                }
            }

            // If no display name, try Firestore
            db.collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val fullName = document.getString("fullName") ?: "User"
                        tvWelcome.text = "Welcome, $fullName!"
                    } else {
                        // Fallback to email
                        tvWelcome.text = "Welcome, ${user.email}!"
                    }
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Error loading user data: ${e.message}")
                    // Fallback to email
                    tvWelcome.text = "Welcome, ${user.email}!"
                }
        } ?: run {
            // No user logged in (shouldn't happen, but just in case)
            tvWelcome.text = "Welcome!"
        }
    }

    private fun logoutUser() {
        auth.signOut()
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}