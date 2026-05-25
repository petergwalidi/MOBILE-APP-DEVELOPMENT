package com.example.studentaccomodationfinder.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.studentaccomodationfinder.data.database.entities.Message
import com.example.studentaccomodationfinder.data.repository.ChatRepository
import com.example.studentaccomodationfinder.data.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    fun getMessagesBetweenUsers(userId: Int, otherUserId: Int): Flow<List<Message>> {
        return chatRepository.getMessagesBetweenUsers(userId, otherUserId)
    }

    fun getMessagesForUser(userId: Int): Flow<List<Message>> {
        return chatRepository.getMessagesForUser(userId)
    }

    suspend fun getUserName(userId: Int): String {
        return userRepository.getUserById(userId)?.name ?: "Unknown User"
    }

    fun sendMessage(senderId: Int, receiverId: Int, content: String, listingId: Int? = null) {
        viewModelScope.launch {
            val message = Message(
                senderId = senderId,
                receiverId = receiverId,
                content = content,
                listingId = listingId
            )
            chatRepository.sendMessage(message)
        }
    }

    companion object {
        fun provideFactory(chatRepository: ChatRepository, userRepository: UserRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ChatViewModel(chatRepository, userRepository) as T
            }
        }
    }
}
