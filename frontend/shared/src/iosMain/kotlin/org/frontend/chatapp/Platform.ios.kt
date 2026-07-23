package org.frontend.chatapp

import platform.UIKit.UIDevice

class IOSPlatform : Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion

    override val baseUrl: String = "http://localhost:8083/"
}

actual fun getPlatform(): Platform = IOSPlatform()