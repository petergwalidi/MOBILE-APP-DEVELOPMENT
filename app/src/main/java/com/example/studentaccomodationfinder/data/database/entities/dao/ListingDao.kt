package com.example.studentaccomodationfinder.data.database.entities.dao

import androidx.room.*
import com.example.studentaccomodationfinder.data.database.entities.Listing
import kotlinx.coroutines.flow.Flow

@Dao
interface ListingDao{

    @Insert
    suspend fun insert(listing: Listing): Long

    @Update
    suspend fun update(listing: Listing): Int

    @Delete
    suspend fun delete(listing: Listing): Int

    @Query("SELECT * FROM listings ORDER BY createdAt DESC")
    fun getAllListings(): Flow<List<Listing>>

    @Query("SELECT * FROM listings WHERE userId = :userId")
    fun getListingByUser(userId : Int): Flow<List<Listing>>

    @Query("SELECT * FROM listings WHERE id = :id")
    suspend fun getListingById(id: Int): Listing?

    @Query("SELECT * FROM listings WHERE category = :category")
    fun getListingByCategory(category: String): Flow<List<Listing>>



}