package com.example.studentaccomodationfinder.data.repository

import com.example.studentaccomodationfinder.data.database.AppDatabase
import com.example.studentaccomodationfinder.data.database.entities.Reservation
import kotlinx.coroutines.flow.Flow

class ReservationRepository(private val db: AppDatabase) {

    suspend fun createReservation(reservation: Reservation): Long = db.reservationDao().insert(reservation)
    fun getReservationsByUser(userId: Int): Flow<List<Reservation>> = db.reservationDao().getReservationsByUser(userId)
    suspend fun  cancelReservation(reservationId: Int) = db.reservationDao().deleteById(reservationId)
    suspend fun updateReservation(reservation: Reservation) = db.reservationDao().update(reservation)
}