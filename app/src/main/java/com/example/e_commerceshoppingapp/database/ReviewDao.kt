package com.example.e_commerceshoppingapp.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.e_commerceshoppingapp.model.ProductReview

@Dao
interface ReviewDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(review: ProductReview)

    @Query("SELECT * FROM product_reviews WHERE productId = :productId ORDER BY id DESC")
    suspend fun getReviewsForProduct(productId: Int): List<ProductReview>

    @Query("SELECT AVG(rating) FROM product_reviews WHERE productId = :productId")
    suspend fun getAverageRating(productId: Int): Double?
}
