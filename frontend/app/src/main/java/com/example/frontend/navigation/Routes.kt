package com.example.frontend.navigation

object Routes{
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val USERS = "users"
    const val CHAT = "chat/{userId}"
    fun chat(userId: String) = "chat/$userId"
}