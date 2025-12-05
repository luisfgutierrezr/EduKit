package com.example.edukit

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.edukit.items.UserData
import com.example.edukit.databinding.ActivityLoginBinding
import com.example.edukit.items.GeneralThings.Companion.user
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        // Reference to the "Users" node in your Realtime Database
        database = FirebaseDatabase.getInstance().getReference("Users")

        binding.btnLogin.setOnClickListener {
            val email = binding.email.text.toString().trim()
            val password = binding.password.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            // Get the authenticated user
                            val currentUser = firebaseAuth.currentUser
                            currentUser?.let {
                                val userId = it.uid
                                // Retrieve the user data stored in the Realtime Database
                                database.child(userId)
                                    .addListenerForSingleValueEvent(object : ValueEventListener {
                                        override fun onDataChange(snapshot: DataSnapshot) {
                                            val userData = snapshot.getValue(UserData::class.java)

                                            if (userData != null) {
                                                user = userData
                                            }

                                            Toast.makeText(
                                                baseContext,
                                                "Login successful! Welcome ${userData?.fullname ?: "User"}",
                                                Toast.LENGTH_LONG
                                            ).show()

                                            // Proceed to the next activity (e.g., a home or resume screen)
                                            val intent = Intent(
                                                this@LoginActivity,
                                                ResumeActivity::class.java
                                            )
                                            startActivity(intent)
                                            finish()
                                        }

                                        override fun onCancelled(error: DatabaseError) {
                                            Toast.makeText(
                                                baseContext,
                                                "Failed to retrieve user data: ${error.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    })
                            }
                        } else {
                            Toast.makeText(baseContext, "Login fallo!", Toast.LENGTH_LONG).show()
                        }
                    }
            } else {
                Toast.makeText(baseContext, "Please fill in all fields!", Toast.LENGTH_LONG).show()
            }
        }

        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
