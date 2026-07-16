package com.chatApp.backend.chat.repository

import com.chatApp.backend.chat.entity.MessageEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import org.springframework.data.domain.Pageable

@Repository
interface MessageRepository : JpaRepository<MessageEntity, String> {
    //used to get all messages between only two participants
    @Query("""
        SELECT m FROM MessageEntity m 
        WHERE (m.senderId = :user1 AND m.recipientId = :user2) 
           OR (m.senderId = :user2 AND m.recipientId = :user1)
        ORDER BY m.timestamp DESC
    """)

    fun findConversation(user1: String, user2: String, pageable: Pageable): List<MessageEntity>

    fun findByConversationIdOrderByTimestampAsc(conversationId: String): List<MessageEntity>
}