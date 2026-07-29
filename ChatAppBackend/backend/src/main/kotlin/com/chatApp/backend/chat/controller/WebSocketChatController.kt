package com.chatApp.backend.chat.controller

import com.chatApp.backend.chat.dto.MessageResponse
import com.chatApp.backend.chat.dto.SendMessageRequest
import com.chatApp.backend.chat.service.ChatService
import org.springframework.context.annotation.Primary
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.messaging.handler.annotation.SendTo
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Controller
import java.security.Principal

@Controller
class WebSocketChatController (
    private val chatService: ChatService,
    private val messagingTemplate: SimpMessagingTemplate
){
    @MessageMapping("/chat")
    fun hangleMessages(
        @Payload request: SendMessageRequest,
        principal: Principal
    ){
        val response = chatService.sendMessage(principal.name, request)

        messagingTemplate.convertAndSendToUser(
            request.recipientId,
            "queue/message",
            response
            )
    }

}