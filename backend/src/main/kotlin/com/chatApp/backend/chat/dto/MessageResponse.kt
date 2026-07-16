package com.chatApp.backend.chat.dto

data class MessageResponse(
    val id: String,
    val senderId: String,
    val recipientId: String,
    val content: String,
    val timestamp: Long,
    val status: String
)
