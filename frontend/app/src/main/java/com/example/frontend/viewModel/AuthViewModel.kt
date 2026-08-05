package com.example.frontend.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.frontend.model.AuthResponse
import com.example.frontend.model.LoginRequest
import com.example.frontend.model.RegisterRequest
import com.example.frontend.network.ApiConfig
import com.example.frontend.network.ApiService
import com.example.frontend.repository.ChatRepository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel (application: Application): AndroidViewModel(application){
    private val apiService = ApiConfig.getRetrofit().create(ApiService::class.java)
    private val repository = ChatRepository(apiService)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val sharedPreferences = application.getSharedPreferences("chat_prefs", 0)

    fun register(userName: String,email: String, password: String)
    {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.register(
                RegisterRequest(userName, email, password)
            )
            result.fold(
                onSuccess = { authResponse ->
                    saveAuthData(authResponse)
                    _authState.value = AuthState.Success(authResponse)
                }, onFailure = { exception ->
                    _authState.value = AuthState.Error(exception.message ?: "Registration Failed")
                }
            )
        }
    }

    fun login(userName: String, password: String)
    {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.login(LoginRequest(userName, password))
            result.fold(
                onSuccess = { authResponse ->
                    saveAuthData(authResponse)
                    _authState.value = AuthState.Success(authResponse)
                }, onFailure = { exception ->
                    _authState.value = AuthState.Error(exception.message ?: "Failed to login")
                }
            )
        }
    }

    private fun saveAuthData(authResponse: AuthResponse) {
        sharedPreferences.edit().apply {
            putString("token", authResponse.token)
            putString("username", authResponse.username)
            putString("userId", authResponse.userId)
            apply()
        }
    }


    fun logout() {
        sharedPreferences.edit().apply {
            remove("token")
            remove("username")
            remove("userId")
            apply()
        }
        _authState.value = AuthState.Idle
    }

    fun getSavedToken(): String? = sharedPreferences.getString("token", null)
    fun getSavedUserId(): String? = sharedPreferences.getString("userId", null)
    fun getSavedUsername(): String? = sharedPreferences.getString("username", null)

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val authResponse: AuthResponse) : AuthState()
    data class Error(val message: String) : AuthState()
}
}