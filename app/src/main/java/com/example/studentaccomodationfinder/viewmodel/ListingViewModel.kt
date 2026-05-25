package com.example.studentaccomodationfinder.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.studentaccomodationfinder.data.database.entities.Listing
import com.example.studentaccomodationfinder.data.repository.ListingRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ListingViewModel(
    private val listingRepository: ListingRepository
) : ViewModel() {

    private val _listings = MutableStateFlow<List<Listing>>(emptyList())
    val listings: StateFlow<List<Listing>> = _listings.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableSharedFlow<String>()
    val error: SharedFlow<String> = _error.asSharedFlow()

    init {
        loadListings()
    }

    fun loadListings() {
        viewModelScope.launch {
            _isLoading.value = true
            listingRepository.getAllListings()
                .catch { e -> _error.emit(e.message ?: "Unknown error") }
                .collect { listingList ->
                    _listings.value = listingList
                    _isLoading.value = false
                }
        }
    }

    fun getListingById(id: Int): Listing? {
        return _listings.value.find { it.id == id }
    }

    suspend fun createListing(listing: Listing): Long = listingRepository.createListing(listing)

    suspend fun updateListing(listing: Listing) = listingRepository.updateListing(listing)

    suspend fun deleteListing(listing: Listing) = listingRepository.deleteListing(listing)

    companion object {
        fun provideFactory(listingRepository: ListingRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ListingViewModel(listingRepository) as T
            }
        }
    }
}