package com.chatApp.backend.chat.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class SendMessageRequest(
    @field:NotBlank
    @field:Size(max = 5000)
    val content: String,

    @field:NotBlank
    val recipientId: String
)