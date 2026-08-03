package com.chatApp.backend.auth.mapper

import com.chatApp.backend.auth.dto.RegisterRequest
import com.chatApp.backend.auth.dto.UserDto
import com.chatApp.backend.auth.entity.UserEntity

fun RegisterRequest.toEntity(passwordHash: String): UserEntity {
    return UserEntity(
        username = this.username,
        email = this.email,
        passwordHash = passwordHash,
        displayName = this.displayName ?: this.username
    )
}


fun UserEntity.toDto(): UserDto {
    return UserDto(
        id = this.id,
        username = this.username,
        displayName = this.displayName,
        isOnline = this.isOnline,
        lastSeen = this.lastSeen
    )
}