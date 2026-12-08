package com.vinu.apexvinulogic.core.model

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class Consignment(
    val id: String,
    val trackingCode: String,
    val recipientName: String,
    val destinationAddress: String,
    val status: ConsignmentStatus,
    val requiresColdChain: Boolean,
    val targetTempCelsius: Double?,
    val updatedAt: Instant,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

@Serializable
enum class ConsignmentStatus {
    PENDING_PICKUP,
    IN_TRANSIT,
    DELIVERED,
    FAILED_ATTEMPT
}

@Serializable
enum class SyncStatus {
    SYNCED,
    PENDING_UPLOAD,
    CONFLICT
}