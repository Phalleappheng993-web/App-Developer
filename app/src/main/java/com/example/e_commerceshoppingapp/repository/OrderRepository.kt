package com.example.e_commerceshoppingapp.repository

import com.example.e_commerceshoppingapp.database.OrderDao
import com.example.e_commerceshoppingapp.model.Order

class OrderRepository(
    private val orderDao: OrderDao
) {
    suspend fun getOrders(userId: Int): List<Order> {
        return orderDao.getOrderHistory(userId)
    }

    suspend fun placeOrder(order: Order): Long {
        return orderDao.placeOrder(order)
    }
}