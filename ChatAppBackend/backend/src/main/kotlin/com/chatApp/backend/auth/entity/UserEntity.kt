package com.chatApp.backend.auth.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "users")
data class UserEntity(
    @Id
    @Column(length = 36)
    val id: String = UUID.randomUUID().toString(),

    @Column(unique = true, nullable = false, length = 50)
    val username: String,

    @Column(nullable = false, length = 255)
    val passwordHash: String,

    @Column(length = 100)
    val displayName: String = username,

    @Column(unique = true, length = 100)
    val email: String,

    @Column
    var isOnline: Boolean = false,

    @Column
    var lastSeen: Long? = null
)