package com.vinu.apexvinulogic

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform