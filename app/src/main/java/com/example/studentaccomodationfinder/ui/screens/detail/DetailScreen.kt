package com.example.studentaccomodationfinder.ui.screens.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.studentaccomodationfinder.navigation.Screen
import com.example.studentaccomodationfinder.viewmodel.ListingViewModel
import com.example.studentaccomodationfinder.viewmodel.ReservationViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DetailScreen(
    listingId: Int?,
    userId: Int,
    userRole: String,
    navController: NavController,
    listingViewModel: ListingViewModel = viewModel(),
    reservationViewModel: ReservationViewModel = viewModel()
) {
    val listing = listingId?.let { listingViewModel.getListingById(it) }
    var showReservationDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (listing == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Listing not found")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        if (!listing.imageURL.isNullOrBlank()) {
            AsyncImage(
                model = listing.imageURL,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentScale = ContentScale.Crop
            )
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = listing.title, style = MaterialTheme.typography.headlineMedium)
            Text(text = "📍 ${listing.location}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
            
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "P${listing.price} / month", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text(text = "Deposit: P${listing.deposit}", style = MaterialTheme.typography.titleMedium)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "Details", style = MaterialTheme.typography.titleSmall)
                    Text(text = "Status: ${listing.status}", color = if (listing.status == "Available") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                    Text(text = "Category: ${listing.category}")
                    Text(text = "Available from: ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(listing.availabilityDate))}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Amenities:", style = MaterialTheme.typography.titleSmall)
                    Text(text = listing.amenities.ifBlank { "None listed" })
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Description", style = MaterialTheme.typography.titleMedium)
            Text(text = listing.description, style = MaterialTheme.typography.bodyLarge)

            Spacer(modifier = Modifier.height(24.dp))

            if (userRole == "STUDENT") {
                Button(
                    onClick = { showReservationDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = listing.status == "Available"
                ) {
                    Text(if (listing.status == "Available") "Book Now" else "Already Booked")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        navController.navigate("chat/${listing.userId}")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Message Landlord")
                }
            } else if (userRole == "LANDLORD" && listing.userId == userId) {
                Button(
                    onClick = {
                        navController.navigate("edit_listing/${listing.id}")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Edit Listing")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            listingViewModel.deleteListing(listing)
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Listing")
                }
            }
        }
    }

    if (showReservationDialog) {
        AlertDialog(
            onDismissRequest = { showReservationDialog = false },
            title = { Text("Confirm Reservation") },
            text = { Text("Do you want to proceed to payment for this accommodation?") },
            confirmButton = {
                TextButton(onClick = {
                    showReservationDialog = false
                    navController.navigate(Screen.Payment.passId(listing.id))
                }) {
                    Text("Proceed to Payment")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReservationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
