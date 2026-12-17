package com.phytotick.mobile.data.remote.dto.schedule

data class SaveCareScheduleRequest(
    val wateringIntervalDays: Int?,
    val fertilizingIntervalDays: Int?,
    val enabled: Boolean,
)
