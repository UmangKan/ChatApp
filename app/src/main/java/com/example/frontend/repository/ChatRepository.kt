package com.example.frontend.repository

import com.chatapp.network.WebSocketManager
import com.example.frontend.model.AuthResponse
import com.example.frontend.model.LoginRequest
import com.example.frontend.model.MessageResponse
import com.example.frontend.model.RegisterRequest
import com.example.frontend.model.SendMessageRequest
import com.example.frontend.network.ApiService

class ChatRepository (private val apiService: ApiService){
    private var webSocketManager: WebSocketManager?= null

    suspend fun register(request: RegisterRequest): Result<AuthResponse>{
        return try {
            val response = apiService.register(request)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Registration failed: ${response.code()}"))
            }
        }catch (e : Exception)
        {
            Result.failure(e)
        }
    }

    suspend fun login(request: LoginRequest): Result<AuthResponse> {
        return try {
            val response = apiService.login(request)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Login failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getConversation(
        otherUserId: String,
        page: Int,
        token: String
    ): Result<List<MessageResponse>> {
        return try {
            val response = apiService.getConversation(otherUserId, page, token = "Bearer $token")
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to load messages"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    fun connectWebSocket(token: String, userId: String) {
        webSocketManager = WebSocketManager(token, userId)
        webSocketManager?.connect()
    }

    fun sendMessageViaWebSocket(request: SendMessageRequest) {
        webSocketManager?.sendMessage(request)
    }

    fun setOnMessageReceived(listener: (MessageResponse) -> Unit) {
        webSocketManager?.setOnMessageReceived(listener)
    }

    fun disconnectWebSocket() {
        webSocketManager?.disconnect()
    }
}