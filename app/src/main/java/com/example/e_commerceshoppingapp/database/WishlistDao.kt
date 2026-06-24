package com.example.e_commerceshoppingapp.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.e_commerceshoppingapp.model.WishlistItem

@Dao
interface WishlistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(item: WishlistItem)

    @Query("DELETE FROM wishlist_items WHERE userId = :userId AND productId = :productId")
    suspend fun remove(userId: Int, productId: Int)

    @Query("SELECT productId FROM wishlist_items WHERE userId = :userId")
    suspend fun getProductIds(userId: Int): List<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist_items WHERE userId = :userId AND productId = :productId)")
    suspend fun isWishlisted(userId: Int, productId: Int): Boolean
}
