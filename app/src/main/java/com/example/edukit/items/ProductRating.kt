package com.example.edukit.items

/**
 * Represents a product rating in the application.
 * @property productId The unique identifier of the product being rated.
 * @property userId The unique identifier of the user who submitted the rating.
 * @property rating The rating value (from 0 to 5).
 * @property comment Optional comment provided with the rating.
 * @property timestamp The timestamp when the rating was submitted.
 */
data class ProductRating(
    val productId: String = "",
    val userId: String = "",
    val rating: Float = 0.0f,
    val comment: String = "",
    val timestamp: Long = System.currentTimeMillis()
) 