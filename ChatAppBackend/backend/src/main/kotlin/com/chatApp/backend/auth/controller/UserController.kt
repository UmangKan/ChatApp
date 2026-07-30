package com.chatApp.backend.auth.controller

import com.chatApp.backend.auth.dto.UserDto
import com.chatApp.backend.auth.repository.UserRepository
import com.chatApp.backend.auth.service.UserService
import org.springframework.boot.security.autoconfigure.SecurityProperties
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Repository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import java.security.Principal

@Repository
class UserController (
    private val userService: UserService,
){
    @GetMapping
    fun getAllUser(principal: Principal): ResponseEntity<List<UserDto>> {
        val users = userService.getAllUsersExceptCurrentUser(principal.name)
        return ResponseEntity.ok(users)
    }

    @GetMapping("/{userId}")
    fun getUserById(@PathVariable principal: Principal, @PathVariable userId: String): ResponseEntity<UserDto> {
    val user = userService.getUserById(userId)
        return if (user != null) ResponseEntity.ok(user) else ResponseEntity.notFound().build()
    }
}