package com.example.e_commerceshoppingapp.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "product_reviews",
    indices = [Index(value = ["userId", "productId"], unique = true)]
)
data class ProductReview(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val productId: Int,
    val username: String,
    val rating: Int,
    val comment: String,
    val createdAt: String
)
