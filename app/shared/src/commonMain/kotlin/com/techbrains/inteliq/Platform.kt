package com.techbrains.inteliq

interface Platform {
    val name: String
    val defaultBaseUrl: String
    val hasWindowCaptionButtons: Boolean get() = false
}

expect fun getPlatform(): Platform
