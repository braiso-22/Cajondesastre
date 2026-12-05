package com.braiso_22.cajondesastre

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
