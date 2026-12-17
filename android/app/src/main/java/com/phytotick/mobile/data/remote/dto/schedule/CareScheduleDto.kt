package com.phytotick.mobile.data.remote.dto.schedule

data class CareScheduleDto(
    val careScheduleId: String,
    val plantId: String,
    val wateringIntervalDays: Int?,
    val fertilizingIntervalDays: Int?,
    val nextWateringAt: String?,
    val nextFertilizingAt: String?,
    val enabled: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val version: Int,
)
