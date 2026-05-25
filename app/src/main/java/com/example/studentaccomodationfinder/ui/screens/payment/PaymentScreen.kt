package com.example.studentaccomodationfinder.ui.screens.payment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.studentaccomodationfinder.data.database.entities.Reservation
import com.example.studentaccomodationfinder.navigation.Screen
import com.example.studentaccomodationfinder.viewmodel.ListingViewModel
import com.example.studentaccomodationfinder.viewmodel.ReservationViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    listingId: Int,
    userId: Int,
    navController: NavController,
    listingViewModel: ListingViewModel,
    reservationViewModel: ReservationViewModel
) {
    val listing = listingViewModel.getListingById(listingId)
    val scope = rememberCoroutineScope()
    
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment Simulation") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            listing?.let {
                Text("Paying for: ${it.title}", style = MaterialTheme.typography.titleMedium)
                Text("Total Amount: P${it.price}", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(24.dp))
            }

            OutlinedTextField(
                value = cardNumber,
                onValueChange = { if (it.length <= 16) cardNumber = it },
                label = { Text("Card Number") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { if (it.length <= 5) expiryDate = it },
                    label = { Text("MM/YY") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = cvv,
                    onValueChange = { if (it.length <= 3) cvv = it },
                    label = { Text("CVV") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    isProcessing = true
                    scope.launch {
                        // Simulate network delay
                        kotlinx.coroutines.delay(2000)
                        
                        val reservation = Reservation(
                            listingID = listingId,
                            userID = userId,
                            startDate = System.currentTimeMillis(),
                            endDate = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
                            totalPrice = listing?.price ?: 0.0,
                            status = "Confirmed"
                        )
                        val id = reservationViewModel.createReservation(reservation)
                        
                        // Update listing status to Booked
                        listing?.let {
                            listingViewModel.updateListing(it.copy(status = "Booked"))
                        }

                        navController.navigate(Screen.Receipt.passId(id.toInt())) {
                            popUpTo(Screen.Listings.route)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = cardNumber.length == 16 && !isProcessing
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Pay Now")
                }
            }
            
            Text(
                "This is a simulation. Do not enter real card details.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}
