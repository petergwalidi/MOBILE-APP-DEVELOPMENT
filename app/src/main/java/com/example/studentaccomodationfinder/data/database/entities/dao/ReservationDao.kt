package com.example.studentaccomodationfinder.data.database.entities.dao

import androidx.room.*
import com.example.studentaccomodationfinder.data.database.entities.Listing
import com.example.studentaccomodationfinder.data.database.entities.Reservation
import kotlinx.coroutines.flow.Flow

@Dao
interface ReservationDao{

    @Insert
    suspend fun insert(reservation: Reservation): Long

    @Update
    suspend fun update(reservation: Reservation): Int

    @Query ("SELECT * FROM  reservations WHERE userID = :userId")
    fun  getReservationsByUser(userId: Int): Flow<List<Reservation>>

    @Query("SELECT * FROM reservations WHERE listingID = :listingId")
    fun getReservationsForListing(listingId: Int):Flow<List<Reservation>>

    @Query("SELECT * FROM reservations WHERE id = :id")
    suspend fun getReservationById(id: Int): Reservation?

    @Query("DELETE FROM reservations WHERE id = :id")
    suspend fun deleteById(id:Int): Int


}