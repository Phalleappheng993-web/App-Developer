package com.example.e_commerceshoppingapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val price: Double,
    val imageName: String, // e.g., "product_laptop", "product_phone"
    val stock: Int

)
