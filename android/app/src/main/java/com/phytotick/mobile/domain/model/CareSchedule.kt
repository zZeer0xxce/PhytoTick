
package com.phytotick.mobile.domain.model

import java.time.Instant

data class CareSchedule(
    val id: String,
    val plantId: String,
    val wateringIntervalDays: Int?,
    val fertilizingIntervalDays: Int?,
    val nextWateringAt: Instant?,
    val nextFertilizingAt: Instant?,
    val enabled: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
    val version: Int,
)
