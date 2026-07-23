package org.frontend.chatapp.services

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.serialization.json.Json
import org.frontend.chatapp.dto.AuthResponse
import org.frontend.chatapp.dto.LoginRequest
import org.frontend.chatapp.dto.MessageResponseDto
import org.frontend.chatapp.dto.RegisterRequest
import org.frontend.chatapp.dto.SendMessageRequestDto
import org.frontend.chatapp.getPlatform


class ApiService {
    private val client = HttpClient {
        install(ContentNegotiation)
        {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
            })
        }
        install(WebSockets)
    }

    // Base URL - Different per platform
    val platform = getPlatform()
    val baseUrl = platform.baseUrl // We'll create this

    suspend fun login(request: LoginRequest): AuthResponse {
        return client.post("$baseUrl/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun register(request: RegisterRequest): AuthResponse {
        return client.post("$baseUrl/api/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getConversation(token: String, otherUserId: String, page: Int = 0, size: Int = 20): List<MessageResponseDto> {
        return client.get("$baseUrl/api/chat/conversations/$otherUserId") {
            header("Authorization", "Bearer $token")
            parameter("page", page)
            parameter("size", size)
        }.body()
    }

    suspend fun connectWebSocket(token: String, onMessage: (MessageResponseDto) -> Unit) {
        client.webSocket(
            urlString = "$baseUrl/ws/chat",
            request = { header("Authorization", "Bearer $token") }
        ) {
            for (frame in incoming) {
                if (frame is Frame.Text) {
                    val message = Json.decodeFromString<MessageResponseDto>(frame.readText())
                    onMessage(message)
                }
            }
        }
    }


    suspend fun sendMessage(token: String, request: SendMessageRequestDto): MessageResponseDto {
        return client.post("$baseUrl/api/chat/messages") {
            contentType(ContentType.Application.Json)
            header("Authorization", "Bearer $token")
            setBody(request)
        }.body()
    }
}