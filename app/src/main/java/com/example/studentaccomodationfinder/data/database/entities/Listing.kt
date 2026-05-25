package com.example.studentaccomodationfinder.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "listings")
data class Listing(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val price: Double,
    val imageURL: String? = null,
    val userId: Int,
    val category: String,
    val description: String,
    val location: String = "",
    val amenities: String = "", // Comma-separated list
    val availabilityDate: Long = System.currentTimeMillis(),
    val deposit: Double = 0.0,
    val status: String = "Available", // "Available" or "Booked"
    val createdAt: Long = System.currentTimeMillis()
)