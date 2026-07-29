package com.chatApp.backend.auth.controller

import com.chatApp.backend.auth.dto.AuthResponse
import com.chatApp.backend.auth.dto.LoginRequest
import com.chatApp.backend.auth.dto.RegisterRequest
import com.chatApp.backend.auth.service.AuthService
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RequestMapping("/api/auth")
@RestController
class AuthController (
    private val authService: AuthService
)
{
    @PostMapping("/register")
    fun register (@Valid @RequestBody request: RegisterRequest) : ResponseEntity<AuthResponse>
    {
        return try {
            ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().build()
        }
    }
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<AuthResponse> {
        return try {
            ResponseEntity.ok(authService.login(request))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().build()
        }
    }

    @PostMapping("/logout")
    fun logout(): ResponseEntity<Map<String, Any>> {

        return ResponseEntity.ok(mapOf(
            "success" to true,
            "message" to "Logged out successfully",
            "note" to "Please delete your token on client side"
        ))
    }
}