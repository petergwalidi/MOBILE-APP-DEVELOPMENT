package com.example.studentaccomodationfinder.utils

import com.example.studentaccomodationfinder.data.database.entities.Listing
import kotlin.random.Random

object ListingDataSeeder {
    private val locations = listOf(
        "Broadhurst", "Phakalane", "Gaborone West Phase 1", "Gaborone West Phase 2",
        "Tlokweng", "Block 6", "Block 8", "Block 10", "Village", "Fairgrounds",
        "Main Mall", "Extension 9", "Extension 11", "Tsholofelo", "Ledumang"
    )

    private val categories = listOf("Studio", "Shared Room", "Single Room", "Apartment", "En-suite")
    
    private val adjectives = listOf("Cozy", "Modern", "Spacious", "Quiet", "Student-friendly", "Affordable", "Luxury")
    
    private val amenitiesList = listOf("Wifi", "Parking", "Laundry", "Security", "AC", "Gym", "Pool", "Near Bus Stop")

    fun generate50Listings(landlordId: Int): List<Listing> {
        val listings = mutableListOf<Listing>()
        for (i in 1..50) {
            val location = locations.random()
            val category = categories.random()
            val adj = adjectives.random()
            val price = Random.nextInt(1500, 6500).toDouble()
            val deposit = price * 0.5
            
            // Randomly select 3-5 amenities
            val amenities = amenitiesList.shuffled().take(Random.nextInt(3, 6)).joinToString(", ")

            val imageKeyword = when (category) {
                "Studio" -> "studio,apartment"
                "Shared Room" -> "bedroom,hostel"
                "Single Room" -> "bedroom"
                "Apartment" -> "apartment,interior"
                "En-suite" -> "ensuite,bedroom"
                else -> "room,interior"
            }

            listings.add(
                Listing(
                    title = "$adj $category in $location",
                    price = price,
                    description = "A very $adj $category located in the heart of $location. Perfect for students looking for a quiet place to study. Includes $amenities.",
                    category = category,
                    location = location,
                    amenities = amenities,
                    deposit = deposit,
                    userId = landlordId,
                    status = "Available",
                    imageURL = "https://loremflickr.com/400/300/$imageKeyword/all?lock=$i",
                    availabilityDate = System.currentTimeMillis() + (Random.nextLong(0, 30) * 24 * 60 * 60 * 1000)
                )
            )
        }
        return listings
    }
}
