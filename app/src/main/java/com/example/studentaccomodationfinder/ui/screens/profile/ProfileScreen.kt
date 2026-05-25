package com.example.studentaccomodationfinder.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.studentaccomodationfinder.data.repository.UserRepository
import com.example.studentaccomodationfinder.navigation.Screen
import com.example.studentaccomodationfinder.utils.ListingDataSeeder
import com.example.studentaccomodationfinder.utils.PreferenceManager
import com.example.studentaccomodationfinder.viewmodel.ListingViewModel
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    navController: NavController,
    preferenceManager: PreferenceManager,
    userRepository: UserRepository,
    listingViewModel: ListingViewModel = viewModel()
) {
    var userEmail by remember { mutableStateOf("") }
    var userName by remember { mutableStateOf("") }
    val userRole by preferenceManager.getUserRole().collectAsState(initial = "")
    val userId by preferenceManager.getUserId().collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    LaunchedEffect(userId) {
        preferenceManager.getUserEmail().collect { email ->
            userEmail = email ?: "Not logged in"
        }
    }

    // Fetch user name when userId is available
    if (userId != null) {
        val nameState = produceState(initialValue = "Loading...", key1 = userId) {
            value = userRepository.getUserById(userId!!)?.name ?: "Unknown"
        }
        userName = nameState.value
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Name: ${userName.ifBlank { "User" }}", style = MaterialTheme.typography.bodyLarge)
                Text("Email: $userEmail", style = MaterialTheme.typography.bodyLarge)
                Text("Role: $userRole", style = MaterialTheme.typography.bodyLarge)
                if (userId != null) {
                    Text("User ID: $userId", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        
        if (userRole == "LANDLORD" && userId != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    scope.launch {
                        val demoListings = ListingDataSeeder.generate50Listings(userId!!)
                        demoListings.forEach { listingViewModel.createListing(it) }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Populate with 50 Demo Listings")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                scope.launch {
                    preferenceManager.clear()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }
    }
}
