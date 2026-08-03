package com.chatApp.backend.auth.dto

data class UserDto(
    val id: String,
    val username: String,
    val displayName: String,
    val isOnline: Boolean,
    val lastSeen: Long?


)