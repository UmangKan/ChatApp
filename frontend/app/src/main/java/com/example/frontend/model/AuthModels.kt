package com.example.frontend.model

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val username: String,
    val userId: String
)

data class UserDto(
    val id: String,
    val username: String,
    val displayName: String,
    val email: String?,
    val isOnline: Boolean,
    val lastSeen: Long?
)