package com.example.studentaccomodationfinder


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.studentaccomodationfinder.data.database.AppDatabase
import com.example.studentaccomodationfinder.data.repository.ChatRepository
import com.example.studentaccomodationfinder.data.repository.ListingRepository
import com.example.studentaccomodationfinder.data.repository.ReservationRepository
import com.example.studentaccomodationfinder.data.repository.UserRepository
import com.example.studentaccomodationfinder.navigation.AppNavigation
import com.example.studentaccomodationfinder.ui.theme.YourAppTheme
import com.example.studentaccomodationfinder.utils.PreferenceManager


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val userRepository = UserRepository(database)
        val listingRepository = ListingRepository(database)
        val reservationRepository = ReservationRepository(database)
        val chatRepository = ChatRepository(database.messageDao())
        val preferenceManager = PreferenceManager(this)

        setContent {
            YourAppTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation(
                        userRepository = userRepository,
                        listingRepository = listingRepository,
                        reservationRepository = reservationRepository,
                        chatRepository = chatRepository,
                        preferenceManager = preferenceManager
                    )
                }
            }
        }
    }
}