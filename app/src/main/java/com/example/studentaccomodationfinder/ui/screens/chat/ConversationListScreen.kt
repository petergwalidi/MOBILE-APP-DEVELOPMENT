package com.example.studentaccomodationfinder.ui.screens.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.navigation.NavController
import com.example.studentaccomodationfinder.data.database.entities.Message
import com.example.studentaccomodationfinder.viewmodel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationListScreen(
    userId: Int,
    navController: NavController,
    chatViewModel: ChatViewModel
) {
    val messages by chatViewModel.getMessagesForUser(userId).collectAsState(initial = emptyList())
    
    val conversations = remember(messages) {
        messages.groupBy { 
            if (it.senderId == userId) it.receiverId else it.senderId 
        }.map { (otherUserId, msgs) ->
            otherUserId to msgs.first() // Show the latest message
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Messages") }) }
    ) { padding ->
        if (conversations.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No messages yet")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(conversations) { (otherUserId, lastMessage) ->
                    val otherUserName by produceState(initialValue = "User $otherUserId", key1 = otherUserId) {
                        value = chatViewModel.getUserName(otherUserId)
                    }
                    
                    ListItem(
                        headlineContent = { Text(otherUserName) },
                        supportingContent = { Text(lastMessage.content) },
                        modifier = Modifier.clickable {
                            navController.navigate("chat/$otherUserId")
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
