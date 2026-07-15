package com.chatApp.backend.common.security

import io.jsonwebtoken.security.Message
import org.springframework.messaging.MessageChannel
import org.springframework.messaging.simp.stomp.StompHeaderAccessor
import org.springframework.messaging.support.ChannelInterceptor
import org.springframework.stereotype.Component

@Component
class WebSocketAuthInterceptor(
    private val jwtTokenProvider: JwtTokenProvider) : ChannelInterceptor {
    override fun preSend(
        message: org.springframework.messaging.Message<*>,
        channel: MessageChannel
    ): org.springframework.messaging.Message<*>? {
        return super.preSend(message, channel)
    }
}