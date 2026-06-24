package com.example.e_commerceshoppingapp.repository

import com.example.e_commerceshoppingapp.database.UserDao
import com.example.e_commerceshoppingapp.model.User

class UserRepository(private val userDao: UserDao) {

    suspend fun register(user: User): Long {
        return userDao.registerUser(user)
    }

    suspend fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)
    }
}