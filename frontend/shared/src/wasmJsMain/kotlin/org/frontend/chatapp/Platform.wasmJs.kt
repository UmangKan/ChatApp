package org.frontend.chatapp

class WasmPlatform : Platform {
    override val name: String = "WasmJS"

    override val baseUrl: String = "http://localhost:8083/"
}

actual fun getPlatform(): Platform = WasmPlatform()