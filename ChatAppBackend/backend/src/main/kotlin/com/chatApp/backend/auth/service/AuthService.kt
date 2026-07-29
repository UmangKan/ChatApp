package com.chatApp.backend.auth.service

import com.chatApp.backend.auth.dto.AuthResponse
import com.chatApp.backend.auth.dto.LoginRequest
import com.chatApp.backend.auth.dto.RegisterRequest
import com.chatApp.backend.auth.entity.UserEntity
import com.chatApp.backend.auth.mapper.toEntity
import com.chatApp.backend.auth.repository.UserRepository
import com.chatApp.backend.common.security.JwtTokenProvider
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.net.http.HttpRequest

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtTokenProvider: JwtTokenProvider
) {

    fun register(request: RegisterRequest): AuthResponse {
        // Validate
        if (userRepository.existsByUsername(request.username)) {
            throw IllegalArgumentException("Username already taken")
        }
        if (userRepository.existsByEmail(request.email)) {
            throw IllegalArgumentException("Email already registered")
        }

        val user = request.toEntity(passwordEncoder.encode(request.password)!!)
        val savedUser = userRepository.save(user)

        // Generate token
        val token = jwtTokenProvider.generateToken(savedUser.id, savedUser.username)

        return AuthResponse(
            token = token,
            userId = savedUser.id,
            username = savedUser.username,
            displayName = savedUser.displayName,
            expiresAt = System.currentTimeMillis() + 86400000 // 24h
        )
    }

    fun login(request: LoginRequest): AuthResponse {
        val user = userRepository.findByUsername(request.username)
            .orElseThrow { IllegalArgumentException("Invalid credentials") }

        if (!passwordEncoder.matches(request.password, user.passwordHash)) {
            throw IllegalArgumentException("Invalid credentials")
        }

        val token = jwtTokenProvider.generateToken(user.id, user.username)

        return AuthResponse(
            token = token,
            userId = user.id,
            username = user.username,
            displayName = user.displayName,
            expiresAt = System.currentTimeMillis() + 86400000
        )
    }

}
