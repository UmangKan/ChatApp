package org.frontend.chatapp

import web.navigator.navigator

class JsPlatform : Platform {
    private val userAgent = navigator.userAgent
    private val browserList = listOf("Chrome", "Firefox", "Safari", "Edge")

    override val name: String = userAgent.findAnyOf(browserList, ignoreCase = true)
        ?.let { (startIndex) -> userAgent.substring(startIndex).substringBefore(" ") }
        ?: "Unknown"

    override val baseUrl: String = "http://localhost:8083/"  // ✅ Add this
}

actual fun getPlatform(): Platform = JsPlatform()