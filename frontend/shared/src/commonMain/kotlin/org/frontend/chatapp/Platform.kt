package org.frontend.chatapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform