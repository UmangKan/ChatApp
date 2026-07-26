package com.example.frontend.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.frontend.network.ApiConfig
import com.example.frontend.network.ApiService
import com.example.frontend.repository.ChatRepository

class AuthViewModel (application: Application): AndroidViewModel(application){
    private val apiService = ApiConfig.getRetrofit().create(ApiService::class.java)
    private val repository = ChatRepository(apiService)

}