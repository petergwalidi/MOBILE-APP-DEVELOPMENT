package com.example.studentaccomodationfinder.data.repository

import com.example.studentaccomodationfinder.data.database.AppDatabase
import com.example.studentaccomodationfinder.data.database.entities.User

class UserRepository(private val db: AppDatabase) {
    suspend fun  register(user: User): Long = db.userDao().insert(user)
    suspend fun login(email: String, password: String ): User? = db.userDao().login(email, password)
    suspend fun getUserById(id: Int): User? = db.userDao().getUserById(id)
}