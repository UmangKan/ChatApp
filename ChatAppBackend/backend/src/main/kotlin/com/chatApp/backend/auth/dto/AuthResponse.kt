package com.chatApp.backend.auth.dto

data class AuthResponse(
    val token: String,
    val userId: String,
    val username: String,
    val displayName: String?,
    val expiresAt: Long
)