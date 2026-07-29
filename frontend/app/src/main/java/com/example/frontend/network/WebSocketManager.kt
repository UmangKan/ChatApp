package com.chatapp.network

import android.annotation.SuppressLint
import android.util.Log
import com.example.frontend.BuildConfig
import com.example.frontend.model.MessageResponse
import com.example.frontend.model.SendMessageRequest
import com.google.gson.Gson
import io.reactivex.disposables.Disposable
import ua.naiksoftware.stomp.Stomp
import ua.naiksoftware.stomp.StompClient
import ua.naiksoftware.stomp.dto.LifecycleEvent
import ua.naiksoftware.stomp.dto.StompHeader
import ua.naiksoftware.stomp.dto.StompMessage

class WebSocketManager(
    private val token: String,
    private val userId: String,
    private val serverUrl: String = BuildConfig.WS_URL
) {
    private var stompClient: StompClient? = null
    private var topicSubscription: Disposable? = null

    @Volatile
    private var messageListener: ((MessageResponse) -> Unit)? = null

    private var shouldReconnect = true
    private val maxReconnectAttempts = 5
    private var reconnectAttempts = 0
    private val reconnectDelay = 5000L

    private val gson = Gson()

    @SuppressLint("CheckResult")
    fun connect() {
        disconnect()

        stompClient = Stomp.over(
            Stomp.ConnectionProvider.OKHTTP,
            serverUrl
        )

        stompClient?.apply {
            withServerHeartbeat(40000)

            lifecycle().subscribe { lifecycleEvent ->
                when (lifecycleEvent.type) {
                    LifecycleEvent.Type.OPENED -> {
                        Log.d("WebSocket", "Connection opened")
                        reconnectAttempts = 0
                        subscribeToTopic()
                    }
                    LifecycleEvent.Type.ERROR -> {
                        Log.e("WebSocket", "Error: ${lifecycleEvent.exception}")
                        attemptReconnect()
                    }
                    LifecycleEvent.Type.CLOSED -> {
                        Log.d("WebSocket", "Connection closed")
                        attemptReconnect()
                    }
                    else -> {}
                }
            }

            val headers = listOf(
                StompHeader("Authorization", "Bearer $token")
            )
            connect(headers)
        }
    }

    private fun subscribeToTopic() {
        topicSubscription?.dispose()

        topicSubscription = stompClient?.topic(
            "/user/$userId/queue/message",
            emptyList<StompHeader>()
        )?.subscribe(
            { stompMessage: StompMessage ->
                try {
                    val message = gson.fromJson(
                        stompMessage.payload,
                        MessageResponse::class.java
                    )
                    messageListener?.invoke(message)
                } catch (e: Exception) {
                    Log.e("WebSocket", "Error parsing message", e)
                }
            },
            { throwable: Throwable ->
                Log.e("WebSocket", "Error in topic subscription", throwable)
            }
        )
    }

    @SuppressLint("CheckResult")
    fun sendMessage(request: SendMessageRequest) {
        if (!isConnected()) {
            Log.w("WebSocket", "Not connected")
            return
        }

        stompClient?.send(
            "/app/chat",
            gson.toJson(request)
        )?.subscribe(
            { Log.d("WebSocket", "Message sent successfully") },
            { error -> Log.e("WebSocket", "Error sending message", error) }
        )
    }

    fun setOnMessageReceived(listener: (MessageResponse) -> Unit) {
        this.messageListener = listener
    }

    fun isConnected(): Boolean {
        return stompClient?.isConnected == true
    }

    fun disconnect() {
        shouldReconnect = false
        topicSubscription?.dispose()
        topicSubscription = null
        stompClient?.disconnect()
        stompClient = null
    }

    fun destroy() {
        disconnect()
        messageListener = null
    }

    private fun attemptReconnect() {
        if (!shouldReconnect || reconnectAttempts >= maxReconnectAttempts) {
            Log.e("WebSocket", "Max reconnection attempts reached or reconnection disabled")
            return
        }

        reconnectAttempts++
        Log.d("WebSocket", "Attempting to reconnect ($reconnectAttempts/$maxReconnectAttempts)")

        Thread {
            try {
                Thread.sleep(reconnectDelay)
                connect()
            } catch (e: InterruptedException) {
                Log.e("WebSocket", "Reconnection interrupted", e)
            }
        }.start()
    }
}