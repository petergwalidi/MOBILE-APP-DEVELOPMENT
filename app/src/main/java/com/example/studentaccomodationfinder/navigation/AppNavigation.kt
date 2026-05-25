package com.example.studentaccomodationfinder.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.studentaccomodationfinder.data.repository.ChatRepository
import com.example.studentaccomodationfinder.data.repository.ListingRepository
import com.example.studentaccomodationfinder.data.repository.ReservationRepository
import com.example.studentaccomodationfinder.data.repository.UserRepository
import com.example.studentaccomodationfinder.ui.screens.authentication.LoginScreen
import com.example.studentaccomodationfinder.ui.screens.authentication.RegisterScreen
import com.example.studentaccomodationfinder.ui.screens.chat.ChatScreen
import com.example.studentaccomodationfinder.ui.screens.chat.ConversationListScreen
import com.example.studentaccomodationfinder.ui.screens.detail.DetailScreen
import com.example.studentaccomodationfinder.ui.screens.listings.AddListingScreen
import com.example.studentaccomodationfinder.ui.screens.listings.ListingsScreen
import com.example.studentaccomodationfinder.ui.screens.payment.PaymentScreen
import com.example.studentaccomodationfinder.ui.screens.payment.ReceiptScreen
import com.example.studentaccomodationfinder.ui.screens.profile.ProfileScreen
import com.example.studentaccomodationfinder.ui.screens.reservation.ReservationScreen
import com.example.studentaccomodationfinder.utils.PreferenceManager
import com.example.studentaccomodationfinder.viewmodel.AuthViewModel
import com.example.studentaccomodationfinder.viewmodel.ChatViewModel
import com.example.studentaccomodationfinder.viewmodel.ListingViewModel
import com.example.studentaccomodationfinder.viewmodel.ReservationViewModel

sealed class Screen(val route: String, val label: String = "", val icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Listings : Screen("listings", "Listings", Icons.AutoMirrored.Filled.FormatListBulleted)
    object AddListing : Screen("add_listing")
    object EditListing : Screen("edit_listing/{listingId}") {
        fun passId(id: Int) = "edit_listing/$id"
    }
    object Detail : Screen("detail/{listingId}") {
        fun passId(id: Int) = "detail/$id"
    }
    object Reservation : Screen("reservation", "My Bookings", Icons.Default.History)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Conversations : Screen("conversations", "Messages", Icons.AutoMirrored.Filled.Chat)
    object Chat : Screen("chat/{otherUserId}") {
        fun passId(id: Int) = "chat/$id"
    }
    object Payment : Screen("payment/{listingId}") {
        fun passId(id: Int) = "payment/$id"
    }
    object Receipt : Screen("receipt/{reservationId}") {
        fun passId(id: Int) = "receipt/$id"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    userRepository: UserRepository,
    listingRepository: ListingRepository,
    reservationRepository: ReservationRepository,
    chatRepository: ChatRepository,
    preferenceManager: PreferenceManager
) {
    val navController = rememberNavController()
    val userId by preferenceManager.getUserId().collectAsState(initial = null)
    val userRole by preferenceManager.getUserRole().collectAsState(initial = null)

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.provideFactory(userRepository, preferenceManager)
    )

    val listingViewModel: ListingViewModel = viewModel(
        factory = ListingViewModel.provideFactory(listingRepository)
    )

    val reservationViewModel: ReservationViewModel = viewModel(
        factory = ReservationViewModel.provideFactory(reservationRepository)
    )

    val chatViewModel: ChatViewModel = viewModel(
        factory = ChatViewModel.provideFactory(chatRepository, userRepository)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Auto-login logic
    LaunchedEffect(userId) {
        if (userId != null && currentDestination?.route == Screen.Login.route) {
            navController.navigate(Screen.Listings.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }

    val showBottomBar = currentDestination?.route in listOf(
        Screen.Listings.route,
        Screen.Reservation.route,
        Screen.Conversations.route,
        Screen.Profile.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    val items = if (userRole == "STUDENT") {
                        listOf(Screen.Listings, Screen.Reservation, Screen.Conversations, Screen.Profile)
                    } else {
                        listOf(Screen.Listings, Screen.Conversations, Screen.Profile)
                    }

                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = null) },
                            label = { Text(screen.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(navController, authViewModel)
            }

            composable(Screen.Register.route) {
                RegisterScreen(navController, authViewModel)
            }

            composable(Screen.Listings.route) {
                ListingsScreen(navController, userRole ?: "", listingViewModel)
            }

            composable(Screen.AddListing.route) {
                userId?.let { id ->
                    AddListingScreen(id, null, navController, listingViewModel)
                }
            }

            composable(
                route = Screen.EditListing.route,
                arguments = listOf(navArgument("listingId") { type = NavType.IntType })
            ) { backStackEntry ->
                val listingId = backStackEntry.arguments?.getInt("listingId")
                userId?.let { id ->
                    AddListingScreen(id, listingId, navController, listingViewModel)
                }
            }

            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("listingId") { type = NavType.IntType })
            ) { backStackEntry ->
                val listingId = backStackEntry.arguments?.getInt("listingId")
                DetailScreen(listingId, userId ?: 0, userRole ?: "", navController, listingViewModel, reservationViewModel)
            }

            composable(Screen.Reservation.route) {
                userId?.let { id ->
                    ReservationScreen(id, navController, reservationViewModel)
                }
            }

            composable(Screen.Conversations.route) {
                userId?.let { id ->
                    ConversationListScreen(id, navController, chatViewModel)
                }
            }

            composable(
                route = Screen.Chat.route,
                arguments = listOf(navArgument("otherUserId") { type = NavType.IntType })
            ) { backStackEntry ->
                val otherUserId = backStackEntry.arguments?.getInt("otherUserId") ?: 0
                userId?.let { id ->
                    ChatScreen(id, otherUserId, navController, chatViewModel)
                }
            }

            composable(Screen.Profile.route) {
                ProfileScreen(navController, preferenceManager, userRepository, listingViewModel)
            }

            composable(
                route = Screen.Payment.route,
                arguments = listOf(navArgument("listingId") { type = NavType.IntType })
            ) { backStackEntry ->
                val listingId = backStackEntry.arguments?.getInt("listingId") ?: 0
                userId?.let { id ->
                    PaymentScreen(listingId, id, navController, listingViewModel, reservationViewModel)
                }
            }

            composable(
                route = Screen.Receipt.route,
                arguments = listOf(navArgument("reservationId") { type = NavType.IntType })
            ) { backStackEntry ->
                val reservationId = backStackEntry.arguments?.getInt("reservationId") ?: 0
                ReceiptScreen(reservationId, navController, reservationViewModel)
            }
        }
    }
}
