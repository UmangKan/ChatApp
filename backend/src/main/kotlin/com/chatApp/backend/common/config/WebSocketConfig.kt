package com.chatApp.backend.common.config

import com.chatApp.backend.common.security.WebSocketAuthInterceptor
import org.springframework.context.annotation.Configuration
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.simp.config.ChannelRegistration
import org.springframework.messaging.simp.config.MessageBrokerRegistry
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker
import org.springframework.web.socket.config.annotation.StompEndpointRegistry
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer

@Configuration
@EnableWebSocketMessageBroker
class WebSocketConfig (
    private val webSocketAuthInterceptor: WebSocketAuthInterceptor
) : WebSocketMessageBrokerConfigurer {
    override fun configureMessageBroker(config: MessageBrokerRegistry) {
        config.enableSimpleBroker("/queue", "/topic")

        config.setApplicationDestinationPrefixes("/app")

        config.setUserDestinationPrefix("/user")
    }
    override fun registerStompEndpoints(registry: StompEndpointRegistry) {
        // WebSocket endpoint that clients connect to
        registry.addEndpoint("/ws")
            .setAllowedOriginPatterns("*")
            //.withSockJS()
    }

    override fun configureClientInboundChannel(registration: ChannelRegistration) {

        registration.interceptors(webSocketAuthInterceptor)
    }
}