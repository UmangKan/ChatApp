package com.example.frontend

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.chatapp.ui.theme.ChatAppTheme
import com.example.frontend.navigation.NavGraph
import java.net.Socket


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChatAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph()
                }
            }
        }
        Thread {
            try {
                val socket = Socket()
                socket.connect(java.net.InetSocketAddress("10.0.2.2", 8083), 5000)
                Log.d("RAW_SOCKET", "TCP CONNECTED SUCCESSFULLY")
                socket.close()
            } catch (e: Exception) {
                Log.e("RAW_SOCKET", "TCP FAILED", e)
            }
        }.start()
    }
}