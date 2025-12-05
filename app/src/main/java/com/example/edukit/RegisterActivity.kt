package com.example.edukit

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.edukit.items.UserData
import com.example.edukit.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        // Reference to the "Users" node in your Realtime Database
        database = FirebaseDatabase.getInstance().getReference("Users")

        binding.btnCreateAccount.setOnClickListener {
            val fullname = binding.etFullName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val address = binding.etDireccion.text.toString().trim()
            val phone = binding.etTelefono.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val repeatPassword = binding.etRepeatPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty() && repeatPassword.isNotEmpty()) {
                if (password != repeatPassword) {
                    Toast.makeText(baseContext, "Passwords do not match!", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                firebaseAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            // Get the new user's UID
                            val userId = firebaseAuth.currentUser?.uid
                            if (userId != null) {
                                // Create a UserData object with the user's details
                                val userData = UserData(
                                    id = userId,
                                    fullname = fullname,
                                    email = email,
                                    address = address,
                                    phone = phone
                                )
                                // Store the user data in the Realtime Database under "Users/userId"
                                database.child(userId).setValue(userData)
                                    .addOnCompleteListener { dbTask ->
                                        if (dbTask.isSuccessful) {
                                            Toast.makeText(baseContext, "Registration successful!", Toast.LENGTH_LONG).show()
                                            // Optionally, transition to the login screen or directly log in
                                            startActivity(Intent(this, LoginActivity::class.java))
                                            finish()
                                        } else {
                                            Toast.makeText(baseContext, "Failed to save user data!", Toast.LENGTH_LONG).show()
                                        }
                                    }
                            } else {
                                Toast.makeText(baseContext, "User ID not found!", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            Toast.makeText(baseContext, "Registration failed!", Toast.LENGTH_LONG).show()
                        }
                    }
            } else {
                Toast.makeText(baseContext, "Please fill in all required fields!", Toast.LENGTH_LONG).show()
            }
        }
    }
}
