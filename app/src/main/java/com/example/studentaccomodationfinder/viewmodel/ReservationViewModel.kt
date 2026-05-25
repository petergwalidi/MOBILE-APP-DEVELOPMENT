package com.example.studentaccomodationfinder.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.studentaccomodationfinder.data.database.entities.Reservation
import com.example.studentaccomodationfinder.data.repository.ReservationRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch


class ReservationViewModel (
    private val reservationRepository: ReservationRepository
): ViewModel(){

    private val _userReservations = MutableStateFlow<List<Reservation>>(emptyList())
    val userReservations : StateFlow<List<Reservation>> = _userReservations.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    fun loadUserReservations(userId: Int){

        viewModelScope.launch {
            _isProcessing.value = true
            reservationRepository.getReservationsByUser(userId)
                .collect { reservations ->
                    _userReservations.value = reservations
                    _isProcessing.value = false
                }
        }
    }

    suspend fun createReservation(reservation: Reservation): Long {
        return reservationRepository.createReservation(reservation)

}
    suspend fun cancelReservation(reservationId: Int) {
        reservationRepository.cancelReservation(reservationId)
    }

    companion object {
        fun provideFactory(reservationRepository: ReservationRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ReservationViewModel(reservationRepository) as T
            }
        }
    }
}
