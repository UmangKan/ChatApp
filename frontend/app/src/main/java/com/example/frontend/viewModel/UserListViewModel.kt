package com.example.frontend.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.frontend.model.UserDto
import com.example.frontend.network.ApiConfig
import com.example.frontend.network.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserListViewModel(
    application: Application,
    private val authViewModel: AuthViewModel
) :   AndroidViewModel(application) {
    private val _users = MutableStateFlow<List<UserDto>>(emptyList())
    val users : StateFlow<List<UserDto>> = _users

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val apiService = ApiConfig.getRetrofit().create(ApiService::class.java)

    fun loadUsers()
    {
        viewModelScope.launch {
            _isLoading.value=true
            _error.value = null
            try {
                val token = authViewModel.getSavedToken() ?:""
                val response = apiService.getUsers("Bearer $token")
                if (response.isSuccessful) {
                    _users.value = response.body() ?: emptyList()
                } else {
                    _error.value = "Failed to load users (${response.code()})"
                }
            }catch (e: Exception)
            {
                _error.value = e.message ?: "Failed to load users"
            }finally {
                _isLoading.value = false
            }
        }
    }

}

class UserListViewModelFactory(
    private val application: Application,
    private val authViewModel: AuthViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserListViewModel::class.java)) {
            return UserListViewModel(application, authViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
