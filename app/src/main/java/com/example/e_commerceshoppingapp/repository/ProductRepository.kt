package com.example.e_commerceshoppingapp.repository

import com.example.e_commerceshoppingapp.database.ProductDao
import com.example.e_commerceshoppingapp.model.Product

class ProductRepository(private val productDao: ProductDao) {

    suspend fun getAllProducts(): List<Product> {
        return productDao.getAllProducts()
    }

    suspend fun getProductsByIds(productIds: List<Int>): List<Product> {
        return if (productIds.isEmpty()) emptyList() else productDao.getProductsByIds(productIds)
    }

    suspend fun getProductById(productId: Int): Product? {
        return productDao.getProductById(productId)
    }
}
