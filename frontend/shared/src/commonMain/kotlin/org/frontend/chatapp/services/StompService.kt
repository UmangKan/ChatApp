package org.frontend.chatapp.services

import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.launch

class StompService {
    private val client = HttpClient {
        install(WebSockets)
    }

    private var session: WebSocketSession? = null
    private val subscriptions = mutableMapOf<String, (String) -> Unit>()
    private var job: Job? = null

    suspend fun connect(url: String, token: String) {
        client.webSocket(url) {
            // Send CONNECT frame
            val connectFrame = buildString {
                appendLine("CONNECT")
                appendLine("Authorization:Bearer $token")
                appendLine("accept-version:1.2")
                appendLine("host:localhost")
                appendLine()
                append('\u0000')
            }
            send(Frame.Text(connectFrame))

            // Store the session reference for later use
            session = this

            // Start listening for incoming frames
            incoming.consumeEach { frame ->
                if (frame is Frame.Text) {
                    val text = frame.readText()
                    handleFrame(text)
                }
            }
        }
    }

    private fun handleFrame(text: String) {
        val lines = text.split("\n")
        val destination = lines.find { it.startsWith("destination:") }
            ?.substringAfter("destination:")?.trim()

        val body = text.substringAfter("\n\n").trimEnd('\u0000')

        subscriptions[destination]?.invoke(body)
    }

    fun subscribe(destination: String, callback: (String) -> Unit) {
        subscriptions[destination] = callback
        CoroutineScope(Dispatchers.Default).launch {
            val subscribeFrame = buildString {
                appendLine("SUBSCRIBE")
                appendLine("destination:$destination")
                appendLine("id:sub-${destination.hashCode()}")
                appendLine()
                append('\u0000')
            }
            session?.send(Frame.Text(subscribeFrame))
        }
    }

    fun send(destination: String, body: String) {
        CoroutineScope(Dispatchers.Default).launch {
            val sendFrame = buildString {
                appendLine("SEND")
                appendLine("destination:$destination")
                appendLine("content-type:application/json")
                appendLine("content-length:${body.length}")
                appendLine()
                append(body)
                append('\u0000')
            }
            session?.send(Frame.Text(sendFrame))
        }
    }

    fun disconnect() {
        job?.cancel()
        CoroutineScope(Dispatchers.Default).launch {
            session?.close()
        }
    }
}