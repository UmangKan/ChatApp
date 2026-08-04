package com.chatApp.backend.auth.service

import com.chatApp.backend.auth.dto.UserDto
import com.chatApp.backend.auth.mapper.toDto
import com.chatApp.backend.auth.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class UserService (
    private val userRepository: UserRepository
){
    fun getAllUsersExceptCurrentUser(currentUserId: String): List<UserDto> {
        return userRepository.findAllExceptId(currentUserId)
            .map { it.toDto()}
    }

    fun getUserById(userId: String): UserDto? {
        return userRepository.findById(userId).orElse(null)?.let {
            it.toDto()
        }
    }
}