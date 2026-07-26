package com.example.frontend.model

data class MessageResponse(
    val id: String,
    val senderId: String,
    val recipientId: String,
    val content: String,
    val timestamp: String,
    val messageType: String = "CHAT"
)

data class SendMessageRequest(
    val recipientId: String,
    val content: String,
    val messageType: String = "CHAT"
)