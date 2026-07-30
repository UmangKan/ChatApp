package com.chatApp.backend.auth.repository

import com.chatApp.backend.auth.entity.UserEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface UserRepository : JpaRepository<UserEntity, String> {
    fun findByUsername(username: String): Optional<UserEntity>
    fun existsByUsername(username: String): Boolean
    fun existsByEmail(email: String): Boolean

    @Query("SELECT u FROM UserEntity u WHERE u.username <> :currentUsername")
    fun findAllExcept(currentUsername: String): List<UserEntity>
}

