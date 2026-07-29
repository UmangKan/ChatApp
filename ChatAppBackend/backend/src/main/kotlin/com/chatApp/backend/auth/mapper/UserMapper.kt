package com.chatApp.backend.auth.mapper

import com.chatApp.backend.auth.dto.RegisterRequest
import com.chatApp.backend.auth.entity.UserEntity

fun RegisterRequest.toEntity(passwordHash: String): UserEntity {
    return UserEntity(
        username = this.username,
        email = this.email,
        passwordHash = passwordHash,
        displayName = this.displayName ?: this.username
    )
}