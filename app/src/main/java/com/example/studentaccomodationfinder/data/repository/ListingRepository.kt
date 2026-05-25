package com.example.studentaccomodationfinder.data.repository

import com.example.studentaccomodationfinder.data.database.AppDatabase
import com.example.studentaccomodationfinder.data.database.entities.Listing
import kotlinx.coroutines.flow.Flow

class ListingRepository(private val db : AppDatabase){
    fun getAllListings(): Flow<List<Listing>> = db.listingDao().getAllListings()

    suspend fun getListingById(id: Int): Listing? = db.listingDao().getListingById(id)

    suspend fun createListing(listing: Listing): Long = db.listingDao().insert(listing)

    suspend fun updateListing(listing: Listing) = db.listingDao().update(listing)

    suspend fun deleteListing(listing: Listing) = db.listingDao().delete(listing)

    fun getListingsByUser(userId: Int): Flow<List<Listing>> = db.listingDao().getListingByUser(userId)
    fun getListingByCategory(category: String ): Flow<List<Listing>> = db.listingDao().getListingByCategory(category)

}