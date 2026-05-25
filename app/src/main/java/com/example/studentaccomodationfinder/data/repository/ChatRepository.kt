package com.example.studentaccomodationfinder.data.repository

import com.example.studentaccomodationfinder.data.database.entities.Message
import com.example.studentaccomodationfinder.data.database.entities.dao.MessageDao
import kotlinx.coroutines.flow.Flow

class ChatRepository(private val messageDao: MessageDao) {
    fun getMessagesBetweenUsers(userId: Int, otherUserId: Int): Flow<List<Message>> {
        return messageDao.getMessagesBetweenUsers(userId, otherUserId)
    }

    fun getMessagesForUser(userId: Int): Flow<List<Message>> {
        return messageDao.getMessagesForUser(userId)
    }

    suspend fun sendMessage(message: Message) {
        messageDao.insertMessage(message)
    }
}
