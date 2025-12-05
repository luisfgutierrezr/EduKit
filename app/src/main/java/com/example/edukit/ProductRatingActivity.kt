package com.example.edukit

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.edukit.items.ProductRating
import com.google.firebase.database.FirebaseDatabase

class ProductRatingActivity : AppCompatActivity() {

    private lateinit var productRatingManager: ProductRatingManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Inflate layout manually
        val view = LayoutInflater.from(this).inflate(com.example.edukit.R.layout.activity_product_rating, null)
        setContentView(view)
        
        productRatingManager = ProductRatingManager(this)
        
        // Get product information from intent extras
        val productId = intent.getStringExtra("PRODUCT_ID") ?: ""
        val productName = intent.getStringExtra("PRODUCT_NAME") ?: ""
        
        if (productId.isEmpty()) {
            Toast.makeText(this, "Error: Producto no identificado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // Check if user has already rated this product
        productRatingManager.hasUserRatedProduct(productId) { hasRated, rating ->
            if (hasRated) {
                Toast.makeText(
                    this,
                    "Ya has calificado este producto con $rating estrellas",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                // Show rating dialog
                productRatingManager.showRatingDialog(productId, productName)
            }
        }
    }
    
    companion object {
        const val EXTRA_PRODUCT_ID = "PRODUCT_ID"
        const val EXTRA_PRODUCT_NAME = "PRODUCT_NAME"
    }
} 