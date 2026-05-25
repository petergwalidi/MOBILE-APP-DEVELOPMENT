package com.example.studentaccomodationfinder.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val email: String,
    val password: String,
    val name: String,
    val role: String // "STUDENT" or "LANDLORD"
) {
    companion object {
        const val ROLE_STUDENT = "STUDENT"
        const val ROLE_LANDLORD = "LANDLORD"
    }
}