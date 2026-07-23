package org.frontend.chatapp.dto

import kotlinx.serialization.Serializable

@Serializable
data class MessageResponseDto(
    val id: String,
    val senderId: String,
    val recipientId: String,
    val content: String,
    val timestamp: Long,
    val status: String
)

@Serializable
data class SendMessageRequestDto(
    val content: String,
    val recipientId: String
)