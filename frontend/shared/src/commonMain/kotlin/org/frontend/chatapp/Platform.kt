package org.frontend.chatapp

interface Platform {
    val name: String
    val baseUrl: String
}

expect fun getPlatform(): Platform