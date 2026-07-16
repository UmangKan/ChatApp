package com.chatApp.backend.chat.controller

import com.chatApp.backend.chat.dto.MessageResponse
import com.chatApp.backend.chat.dto.SendMessageRequest
import com.chatApp.backend.chat.service.ChatService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.security.Principal

@RestController
@RequestMapping("/api/chat")
class ChatController(
    private val chatService: ChatService
) {
    @PostMapping("/messages")
    fun sendMessage(
        @Valid @RequestBody request: SendMessageRequest,
        principal: Principal
    ): ResponseEntity<MessageResponse> {
        val response = chatService.sendMessage(principal.name, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping("/conversations/{otherUserId}")
    fun getConversation(
        @PathVariable otherUserId: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
        principal: Principal
    ): List<MessageResponse> {
        val safeSize = size.coerceIn(1, 100)   // don't let clients ask for 10,000 rows
        return chatService.getConversation(principal.name, otherUserId, page, safeSize)
    }
}