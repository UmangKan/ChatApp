package com.chatApp.backend.auth.service

import com.chatApp.backend.auth.dto.UserDto
import com.chatApp.backend.auth.entity.UserEntity
import com.chatApp.backend.auth.repository.UserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class UserService (
    private val userRepository: UserRepository
){
    fun getAllUsersExceptCurrentUser(currentUsername: String): List<UserDto> {
        return userRepository.findAllExcept(currentUsername)
            .map { user ->
                UserDto(
                    id = user.id,
                    username = user.username,
                    displayname = user.displayName,
                    email = null,
                    isOnline = user.isOnline,
                    lastSeen = user.lastSeen

            ) }
    }

    fun getUserById(userId: String): UserDto? {
        return userRepository.findById(userId).orElse(null)?.let {
            user -> UserDto(
            id = user.id,
            username = user.username,
            displayname = user.displayName,
            email = null,
            isOnline = user.isOnline,
            lastSeen = user.lastSeen
            )
        }
    }
}