package com.example.studentaccomodationfinder.ui.screens.listings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.studentaccomodationfinder.data.database.entities.Listing
import com.example.studentaccomodationfinder.viewmodel.ListingViewModel
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddListingScreen(
    userId: Int,
    listingId: Int? = null,
    navController: NavController,
    listingViewModel: ListingViewModel = viewModel()
) {
    val existingListing = listingId?.let { listingViewModel.getListingById(it) }

    var title by remember { mutableStateOf(existingListing?.title ?: "") }
    var price by remember { mutableStateOf(existingListing?.price?.toString() ?: "") }
    var description by remember { mutableStateOf(existingListing?.description ?: "") }
    var category by remember { mutableStateOf(existingListing?.category ?: "") }
    var location by remember { mutableStateOf(existingListing?.location ?: "") }
    var amenities by remember { mutableStateOf(existingListing?.amenities ?: "") }
    var deposit by remember { mutableStateOf(existingListing?.deposit?.toString() ?: "") }
    var imageUrl by remember { mutableStateOf(existingListing?.imageURL ?: "") }
    var useUrl by remember { mutableStateOf(existingListing?.imageURL?.startsWith("http") ?: true) }

    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            imageUrl = it.toString()
            useUrl = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (listingId == null) "Add New Listing" else "Edit Listing") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price (P/month)") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = deposit,
                    onValueChange = { deposit = it },
                    label = { Text("Deposit (P)") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Category (e.g., Studio, Shared)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = amenities,
                onValueChange = { amenities = it },
                label = { Text("Amenities (wifi, parking, etc.)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Image Selection", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { useUrl = true },
                    modifier = Modifier.weight(1f),
                    colors = if (useUrl) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors()
                ) {
                    Text("Use URL")
                }
                Button(
                    onClick = { launcher.launch("image/*") },
                    modifier = Modifier.weight(1f),
                    colors = if (!useUrl && imageUrl.isNotEmpty() && !imageUrl.startsWith("http")) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors()
                ) {
                    Text("Pick File")
                }
            }
            
            if (useUrl) {
                OutlinedTextField(
                    value = if (imageUrl.startsWith("http")) imageUrl else "",
                    onValueChange = { imageUrl = it },
                    label = { Text("Image URL") },
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (imageUrl.isNotEmpty() && !imageUrl.startsWith("http")) {
                Text("Selected file: ${imageUrl.takeLast(20)}...", style = MaterialTheme.typography.bodySmall)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val listing = Listing(
                        id = listingId ?: 0,
                        title = title,
                        price = price.toDoubleOrNull() ?: 0.0,
                        description = description,
                        category = category,
                        imageURL = imageUrl,
                        userId = userId,
                        location = location,
                        amenities = amenities,
                        deposit = deposit.toDoubleOrNull() ?: 0.0,
                        status = existingListing?.status ?: "Available",
                        availabilityDate = existingListing?.availabilityDate ?: System.currentTimeMillis()
                    )
                    scope.launch {
                        if (listingId == null) {
                            listingViewModel.createListing(listing)
                        } else {
                            listingViewModel.updateListing(listing)
                        }
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank() && price.isNotBlank() && location.isNotBlank()
            ) {
                Text(if (listingId == null) "Create Listing" else "Update Listing")
            }
        }
    }
}
