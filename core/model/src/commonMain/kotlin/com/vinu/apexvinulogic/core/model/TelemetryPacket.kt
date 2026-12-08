package com.vinu.apexvinulogic.core.model

import kotlinx.serialization.Serializable

@Serializable
data class TelemetryPacket(
    val sequenceId: Long,
    val vehicleId: String,
    val timestampEpochMs: Long,
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Float,
    val cargoTempCelsius: Float,
    val batteryVoltage: Float
)