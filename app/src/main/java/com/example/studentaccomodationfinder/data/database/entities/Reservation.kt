package com.example.studentaccomodationfinder.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reservations")
data class Reservation(
    @PrimaryKey(autoGenerate = true)
    val id:Int = 0,
    val listingID: Int,
    val userID: Int,
    val startDate: Long,
    val endDate: Long,
    val totalPrice: Double,
    val status: String ="pending"
)