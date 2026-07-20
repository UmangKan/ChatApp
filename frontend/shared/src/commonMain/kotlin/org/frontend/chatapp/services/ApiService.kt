package org.frontend.chatapp.services

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.frontend.chatapp.Platform
import org.frontend.chatapp.dto.AuthResponse
import org.frontend.chatapp.dto.LoginRequest
import org.frontend.chatapp.dto.RegisterRequest


class ApiService {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
            })
        }
    }

    // Base URL - Different per platform
    private val baseUrl: String
        get() = Platform().getBaseUrl() // We'll create this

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

    suspend fun getMessages(token: String): List<MessageResponse> {
        return client.get("$baseUrl/api/chat/messages") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun sendMessage(token: String, request: SendMessageRequest): MessageResponse {
        return client.post("$baseUrl/api/chat/messages") {
            contentType(ContentType.Application.Json)
            header("Authorization", "Bearer $token")
            setBody(request)
        }.body()
    }
}