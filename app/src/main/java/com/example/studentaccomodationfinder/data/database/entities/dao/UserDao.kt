package com.example.studentaccomodationfinder.data.database.entities.dao

import androidx.room.*
import com.example.studentaccomodationfinder.data.database.entities.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert
    suspend fun insert (user: User): Long

    @Query ("SELECT * FROM users WHERE email = :email AND password = :password")
    suspend fun login (email:String, password: String): User?

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): User?


}