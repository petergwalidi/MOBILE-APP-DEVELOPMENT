package com.example.studentaccomodationfinder.ui.screens.listings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.studentaccomodationfinder.data.database.entities.Listing
import com.example.studentaccomodationfinder.navigation.Screen
import com.example.studentaccomodationfinder.viewmodel.ListingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingsScreen(
    navController: NavController,
    userRole: String,
    listingViewModel: ListingViewModel = viewModel()
) {
    val listings by listingViewModel.listings.collectAsState()
    val isLoading by listingViewModel.isLoading.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    
    // Price Range Filter
    var priceRange by remember { mutableStateOf(0f..10000f) }
    var showFilterDialog by remember { mutableStateOf(false) }

    val filteredListings = remember(listings, searchQuery, priceRange) {
        listings.filter { 
            (it.title.contains(searchQuery, ignoreCase = true) || 
             it.description.contains(searchQuery, ignoreCase = true) ||
             it.category.contains(searchQuery, ignoreCase = true) ||
             it.location.contains(searchQuery, ignoreCase = true)) &&
            (it.price.toFloat() in priceRange)
        }
    }

    Scaffold(
        topBar = { 
            Column {
                TopAppBar(
                    title = { Text("Student Accommodation") },
                    actions = {
                        TextButton(onClick = { showFilterDialog = true }) {
                            Text("Price Filter")
                        }
                    }
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Search location, title, etc...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true
                )
            }
        },
        floatingActionButton = {
            if (userRole == "LANDLORD") {
                FloatingActionButton(onClick = { navController.navigate(Screen.AddListing.route) }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Listing")
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.fillMaxSize())
            } else if (filteredListings.isEmpty()) {
                Text(
                    text = "No listings match your criteria",
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(8.dp)) {
                    items(filteredListings) { listing ->
                        ListingCard(listing = listing) {
                            navController.navigate(Screen.Detail.passId(listing.id))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    if (showFilterDialog) {
        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            title = { Text("Filter by Price") },
            text = {
                Column {
                    Text("Range: P${priceRange.start.toInt()} - P${priceRange.endInclusive.toInt()}")
                    RangeSlider(
                        value = priceRange,
                        onValueChange = { priceRange = it },
                        valueRange = 0f..10000f,
                        steps = 10
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showFilterDialog = false }) { Text("Done") }
            }
        )
    }
}

@Composable
fun ListingCard(listing: Listing, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            if (!listing.imageURL.isNullOrBlank()) {
                AsyncImage(
                    model = listing.imageURL,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = listing.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    Surface(
                        color = if (listing.status == "Available") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = listing.status,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Text(text = "P${listing.price} / month", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                Text(text = "📍 ${listing.location}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Category: ${listing.category}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
