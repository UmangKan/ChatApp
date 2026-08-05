package com.example.frontend.screens

import android.app.Notification
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.frontend.components.ChatInputBar
import com.example.frontend.components.MessageList
import com.example.frontend.viewModel.ChatState
import com.example.frontend.viewModel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    currentUserId: String,
    otherUserId: String,
    onBack: () -> Unit
) {
    val messages by viewModel.messages.collectAsState()
    val chatState by viewModel.chatState.collectAsState()

    // Load conversation
    LaunchedEffect(otherUserId) {
        viewModel.loadConversation(otherUserId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chat") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
        ) {
            // Loading indicator
            if (chatState is ChatState.Loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Messages list
            MessageList(
                messages = messages,
                currentUserId = currentUserId,
                modifier = Modifier.weight(1f)
            )

            // Input bar at bottom
            ChatInputBar(
                onSend = { message ->
                    viewModel.sendMessage(otherUserId, message)
                }
            )

            // Error message
            if (chatState is ChatState.Error) {
                Snackbar(
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text((chatState as ChatState.Error).message)
                }
            }
        }
    }
}

