package com.example.frontend.viewModel

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.lifecycle.AndroidViewModel
import com.example.frontend.model.MessageResponse
import com.example.frontend.network.ApiConfig
import com.example.frontend.network.ApiService
import com.example.frontend.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.viewModelScope
import com.example.frontend.model.SendMessageRequest
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiConfig.getRetrofit().create(ApiService::class.java)

    private val repository = ChatRepository(apiService)

    private val sharedPreferences = application.getSharedPreferences("chat_prefs", 0)

    private val _messages = MutableStateFlow<List<MessageResponse>>(emptyList())
    val messages: StateFlow<List<MessageResponse>> = _messages
    private val _chatState = MutableStateFlow<ChatState>(ChatState.Idle)
    val chatState: StateFlow<ChatState> = _chatState

    init {
        val token = sharedPreferences.getString("token", null)
        val userId = sharedPreferences.getString("userId", null)

        if (token != null && userId != null) {
            connectWebSocket(token, userId)
        }
    }

    private fun connectWebSocket(token: String, userId: String) {
        repository.connectWebSocket(token, userId)
        repository.setOnMessageReceived { message ->
            _messages.value += message
        }
    }
    fun loadConversation(otherUserId: String) {
        viewModelScope.launch {
            _chatState.value = ChatState.Loading
            val token = sharedPreferences.getString("token", null) ?: return@launch

            val result = repository.getConversation(otherUserId, 0, token)
            result.fold(
                onSuccess = { messages ->
                    _messages.value = messages
                    _chatState.value = ChatState.Success
                },
                onFailure = { exception ->
                    _chatState.value = ChatState.Error(exception.message ?: "Failed to load messages")
                }
            )
        }
    }



    @OptIn(ExperimentalTime::class)
    fun sendMessage(recipientId: String, content: String)
    {
        val request = SendMessageRequest(recipientId,content)
        repository.sendMessageViaWebSocket(request)

        val currentUserId = sharedPreferences.getString("userId", null)?: return

        val optimisticMessage = MessageResponse(
            id = "temp_${System.currentTimeMillis()}",
            senderId = currentUserId,
            recipientId = recipientId,
            content = content,
            timestamp = Clock.System.now().toString()
        )
        _messages.value += optimisticMessage
    }
    override fun onCleared() {
        super.onCleared()
        repository.disconnectWebSocket()
    }

}

sealed class ChatState {
    object Idle : ChatState()
    object Loading : ChatState()
    object Success : ChatState()
    data class Error(val message: String) : ChatState()
}