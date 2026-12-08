package com.vinu.apexvinulogic.core.model

import kotlinx.serialization.Serializable

@Serializable
data class AttestationChallenge(
    val nonce: String,
    val expiresAtEpochMs: Long
)

@Serializable
sealed interface AttestationState {
    data object Unverified : AttestationState
    data object Verifying : AttestationState
    data class Verified(val sessionToken: String, val hardwareBacked: Boolean) : AttestationState
    data class Compromised(val reason: String) : AttestationState
}