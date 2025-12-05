package com.example.edukit

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import com.example.edukit.items.GeneralThings.Companion.user
import com.example.edukit.items.ProductRating
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

/**
 * Extension function for RatingBar to handle rating changes
 */
fun RatingBar.setOnRatingChangeListener(listener: (RatingBar, Float, Boolean) -> Unit) {
    this.setOnRatingBarChangeListener { ratingBar, rating, fromUser ->
        listener(ratingBar, rating, fromUser)
    }
}

/**
 * Manager class for handling product ratings
 */
class ProductRatingManager(private val context: Context) {

    private val database = FirebaseDatabase.getInstance().reference

    /**
     * Shows a dialog for rating a product
     * @param productId The ID of the product being rated
     * @param productName The name of the product
     */
    fun showRatingDialog(productId: String, productName: String) {
        // Create dialog through inflation instead of using resource ID directly
        val inflater = LayoutInflater.from(context)
        val dialogView = inflater.inflate(com.example.edukit.R.layout.dialog_product_rating, null)
        
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogView)

        // Set the product name
        val tvProductTitle = dialogView.findViewById<TextView>(com.example.edukit.R.id.tv_product_title)
        tvProductTitle.text = productName

        // Rating bar and rating value text
        val ratingBar = dialogView.findViewById<RatingBar>(com.example.edukit.R.id.dialog_rating_bar)
        val ratingValueText = dialogView.findViewById<TextView>(com.example.edukit.R.id.tv_dialog_rating_value)

        // Comment field
        val commentEditText = dialogView.findViewById<EditText>(com.example.edukit.R.id.et_rating_comment)

        // Update rating value text when rating changes
        ratingBar.setOnRatingChangeListener { _, rating, _ ->
            ratingValueText.text = rating.toString()
        }

        // Set up buttons
        val cancelButton = dialogView.findViewById<Button>(com.example.edukit.R.id.btn_cancel_rating)
        val submitButton = dialogView.findViewById<Button>(com.example.edukit.R.id.btn_submit_dialog_rating)

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        submitButton.setOnClickListener {
            val rating = ratingBar.rating
            val comment = commentEditText.text.toString().trim()
            
            if (rating == 0f) {
                Toast.makeText(context, "Por favor selecciona una calificación", Toast.LENGTH_SHORT).show()
            } else {
                submitRating(productId, rating, comment, dialog)
            }
        }

        dialog.show()
    }

    /**
     * Submit a rating to Firebase
     */
    private fun submitRating(productId: String, rating: Float, comment: String, dialog: Dialog) {
        val userId = user.id
        val productRating = ProductRating(
            productId = productId,
            userId = userId,
            rating = rating,
            comment = comment
        )

        // Save rating to Firebase
        database.child("ratings").child(productId).child(userId).setValue(productRating)
            .addOnSuccessListener {
                Toast.makeText(context, "¡Gracias por tu calificación!", Toast.LENGTH_SHORT).show()
                updateProductAverageRating(productId)
                dialog.dismiss()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    context,
                    "Error al enviar calificación: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    /**
     * Update the average rating for a product
     */
    private fun updateProductAverageRating(productId: String) {
        database.child("ratings").child(productId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var totalRating = 0f
                var count = 0

                for (ratingSnapshot in snapshot.children) {
                    val productRating = ratingSnapshot.getValue(ProductRating::class.java)
                    productRating?.let {
                        totalRating += it.rating
                        count++
                    }
                }

                val averageRating = if (count > 0) totalRating / count else 0f
                
                // Update the product's average rating
                database.child("products").child(productId).child("averageRating").setValue(averageRating)
                database.child("products").child(productId).child("ratingCount").setValue(count)
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        })
    }

    /**
     * Get the average rating for a product
     * @param productId The ID of the product
     * @param callback Callback with the average rating and count
     */
    fun getProductAverageRating(productId: String, callback: (averageRating: Float, count: Int) -> Unit) {
        database.child("products").child(productId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val averageRating = snapshot.child("averageRating").getValue(Float::class.java) ?: 0f
                val count = snapshot.child("ratingCount").getValue(Int::class.java) ?: 0
                callback(averageRating, count)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(0f, 0)
            }
        })
    }

    /**
     * Check if user has already rated this product
     * @param productId The ID of the product
     * @param callback Callback with whether the user has rated this product
     */
    fun hasUserRatedProduct(productId: String, callback: (hasRated: Boolean, rating: Float) -> Unit) {
        val userId = user.id
        database.child("ratings").child(productId).child(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val productRating = snapshot.getValue(ProductRating::class.java)
                    if (productRating != null) {
                        callback(true, productRating.rating)
                    } else {
                        callback(false, 0f)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false, 0f)
                }
            })
    }
} 