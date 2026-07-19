package org.frontend.chatapp.dto

import kotlinx.serialization.Serializable


@Serializable
data class LoginRequest(
    val username: String, val password: String
)

@Serializable
data class RegisterRequest(
    val username: String, val password: String, val email: String, val displayName: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val userId: String,
    val username: String,
    val displayName: String?,
    val expiresAt: Long
)