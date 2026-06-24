package com.example.e_commerceshoppingapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val orderId: Int = 0,
    val userId: Int,
    val totalPrice: Double,
    val orderDate: String,
    val itemsSummary: String // Stores a simple text breakdown, e.g., "Laptop x1, Watch x2"
)