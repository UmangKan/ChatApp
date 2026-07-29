package com.chatApp.backend.chat.service

import com.chatApp.backend.chat.dto.MessageResponse
import com.chatApp.backend.chat.dto.SendMessageRequest
import com.chatApp.backend.chat.entity.MessageEntity
import com.chatApp.backend.chat.repository.MessageRepository
import org.springframework.data.domain.PageRequest
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Service

@Service
class ChatService(
    private val messageRepository : MessageRepository,
    private val messagingTemplate: SimpMessagingTemplate
) {
    fun sendMessage(senderId: String, request: SendMessageRequest): MessageResponse {
        val message = MessageEntity(
            senderId = senderId,
            recipientId = request.recipientId,
            content = request.content,
            conversationId = generateConversationId(senderId, request.recipientId)
        )

        val savedMessage = messageRepository.save(message)

        val response = MessageResponse(
            id = savedMessage.id,
            senderId = savedMessage.senderId,
            recipientId = savedMessage.recipientId,
            content = savedMessage.content,
            timestamp = savedMessage.timestamp,
            status = savedMessage.status.name
        )
        // Send to recipient via WebSocket
        messagingTemplate.convertAndSendToUser(
            request.recipientId,
            "/queue/messages",
            response
        )

        // Send back to sender for confirmation
        messagingTemplate.convertAndSendToUser(
            senderId,
            "/queue/messages",
            response
        )

        return response
    }

    private fun generateConversationId(user1: String, user2: String): String {
        return listOf(user1, user2).sorted().joinToString("_")
    }

    fun getConversation(userId: String, otherUserId: String, page: Int, size: Int): List<MessageResponse> {
        val pageable = PageRequest.of(page, size)
        return messageRepository.findConversation(userId, otherUserId, pageable)
            .map { msg ->
                MessageResponse(
                    id = msg.id,
                    senderId = msg.senderId,
                    recipientId = msg.recipientId,
                    content = msg.content,
                    timestamp = msg.timestamp,
                    status = msg.status.name
                )
            }
    }
}