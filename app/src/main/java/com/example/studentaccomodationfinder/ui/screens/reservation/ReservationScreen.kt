package com.example.studentaccomodationfinder.ui.screens.reservation


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.studentaccomodationfinder.data.database.entities.Reservation
import com.example.studentaccomodationfinder.viewmodel.ReservationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationScreen(
    userId: Int,
    navController: NavController,
    reservationViewModel: ReservationViewModel = viewModel()
) {
    val reservations by reservationViewModel.userReservations.collectAsState()
    val isProcessing by reservationViewModel.isProcessing.collectAsState()

    LaunchedEffect(userId) {
        reservationViewModel.loadUserReservations(userId)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("My Bookings") }) }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (isProcessing) {
                CircularProgressIndicator(modifier = Modifier.fillMaxSize())
            } else if (reservations.isEmpty()) {
                Text(
                    text = "No bookings yet",
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(8.dp)) {
                    items(reservations) { reservation ->
                        ReservationCard(reservation = reservation) {
                            // Cancel logic
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ReservationCard(reservation: Reservation, onCancel: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Booking #${reservation.id}", style = MaterialTheme.typography.titleMedium)
            Text("Total: P${reservation.totalPrice}")
            Text("Status: ${reservation.status}")
            if (reservation.status == "pending") {
                Button(onClick = onCancel, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text("Cancel Booking")
                }
            }
        }
    }
}