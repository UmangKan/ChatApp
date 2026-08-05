package com.example.frontend.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.frontend.model.MessageResponse
import com.example.frontend.network.ApiConfig
import com.example.frontend.network.ApiService
import com.example.frontend.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.viewModelScope
import com.example.frontend.model.SendMessageRequest
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiConfig.getRetrofit().create(ApiService::class.java)

    private val repository = ChatRepository(apiService)

    private val sharedPreferences = application.getSharedPreferences("chat_prefs", 0)

    private val gson = Gson()

    private val _messages = MutableStateFlow<List<MessageResponse>>(emptyList())
    val messages: StateFlow<List<MessageResponse>> = _messages
    private val _chatState = MutableStateFlow<ChatState>(ChatState.Idle)
    val chatState: StateFlow<ChatState> = _chatState

    private var currentConversationKey: String? = null

    init {
        val token = sharedPreferences.getString("token", null)
        val userId = sharedPreferences.getString("userId", null)

        if (token != null && userId != null) {
            sessionSetup(token, userId)
        }
    }

    private fun sessionSetup(token: String, userId: String) {
        repository.disconnectWebSocket()
        repository.connectWebSocket(token, userId)
        repository.setOnMessageReceived { message ->
            _messages.value += message
            persistConversation(currentConversationKey, _messages.value)
        }
    }

    fun refreshSession(token: String, userId: String) {
        sessionSetup(token, userId)
    }

    private fun conversationKey(user1: String, user2: String): String =
        listOf(user1, user2).sorted().joinToString("_")

    private fun loadCachedConversation(key: String): List<MessageResponse> {
        val json = sharedPreferences.getString("conversation_$key", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<MessageResponse>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun persistConversation(key: String?, messages: List<MessageResponse>) {
        if (key == null) return
        sharedPreferences.edit().putString("conversation_$key", gson.toJson(messages)).apply()
    }

    fun loadConversation(otherUserId: String) {
        val userId = sharedPreferences.getString("userId", null) ?: return
        currentConversationKey = conversationKey(userId, otherUserId)

        _messages.value = loadCachedConversation(currentConversationKey!!)
        _chatState.value = ChatState.Success

        viewModelScope.launch {
            val token = sharedPreferences.getString("token", null) ?: return@launch
            _chatState.value = ChatState.Loading

            val result = repository.getConversation(otherUserId, 0, token)
            result.fold(
                onSuccess = { serverMessages ->
                    val existing = _messages.value
                    val serverIds = serverMessages.map { it.id }.toSet()
                    val merged = serverMessages + existing.filterNot { it.id in serverIds }
                    _messages.value = merged
                    persistConversation(currentConversationKey, merged)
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
        persistConversation(currentConversationKey, _messages.value)
    }

    fun onLogout() {
        repository.disconnectWebSocket()
        _messages.value = emptyList()
        _chatState.value = ChatState.Idle
        currentConversationKey = null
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
