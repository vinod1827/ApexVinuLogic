package com.vinu.apexvinulogic.core.security

import com.vinu.apexvinulogic.core.model.AttestationChallenge
import com.vinu.apexvinulogic.core.model.AttestationState

interface DeviceAttestor {
    suspend fun attestDevice(challenge: AttestationChallenge): AttestationState
    fun isDeviceCompromised(): Boolean
}

interface SecureTokenStore {
    fun saveSessionToken(token: String)
    fun getSessionToken(): String?
    fun clearSessionToken()
}

expect class PlatformSecurityProvider {
    fun createAttestor(): DeviceAttestor
    fun createTokenStore(): SecureTokenStore
}