package com.kmpbits.detektcustomrulesdemokmp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform