package com.chatApp.backend.chat.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "messages")
data class MessageEntity(
    @Id
    @Column(length = 36)
    val id: String = UUID.randomUUID().toString(),

    @Column(nullable = false, length = 36)
    val senderId: String,

    @Column(nullable = false, length = 36)
    val recipientId: String,

    @Column(nullable = false, length = 5000)
    val content: String,

    @Column(nullable = false)
    val timestamp: Long = Instant.now().toEpochMilli(),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: MessageStatus = MessageStatus.SENT,

    @Column(length = 73, nullable = false)
    val conversationId: String
)

enum class MessageStatus {
    SENT, DELIVERED, READ
}