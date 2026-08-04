package com.chatApp.backend.auth.controller

import com.chatApp.backend.auth.dto.UserDto
import com.chatApp.backend.auth.service.UserService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.security.Principal

@RestController
@RequestMapping("/api/users")
class UserController (
    private val userService: UserService,
){
    @GetMapping
    fun getAllUser(principal: Principal): ResponseEntity<List<UserDto>> {
        val users = userService.getAllUsersExceptCurrentUser(principal.name)
        return ResponseEntity.ok(users)
    }

    @GetMapping("/{userId}")
    fun getUserById(@PathVariable userId: String): ResponseEntity<UserDto> {
        val user = userService.getUserById(userId)
        return if (user != null) ResponseEntity.ok(user) else ResponseEntity.notFound().build()
    }
}
