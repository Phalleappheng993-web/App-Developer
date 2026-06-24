package com.example.e_commerceshoppingapp.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import com.example.e_commerceshoppingapp.model.CartItem
import com.example.e_commerceshoppingapp.model.Order

@Dao
interface OrderDao {
    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    suspend fun getCartItems(userId: Int): List<CartItem>

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND productId = :productId LIMIT 1")
    suspend fun getCartItem(userId: Int, productId: Int): CartItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToCart(cartItem: CartItem): Long

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :cartItemId")
    suspend fun updateCartQuantity(cartItemId: Int, quantity: Int)

    @Delete
    suspend fun removeCartItem(cartItem: CartItem)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    suspend fun clearCart(userId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun placeOrder(order: Order): Long

    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY orderId DESC")
    suspend fun getOrderHistory(userId: Int): List<Order>

    // Admin
    @Query("SELECT * FROM orders ORDER BY orderId DESC")
    suspend fun getAllOrders(): List<Order>
}