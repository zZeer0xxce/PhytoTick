package com.phytotick.mobile.data.remote.dto.care

data class CreateCareRecordRequest(
    val type: String,
    val occurredAt: String,
    val note: String?,
)

data class UpdateCareRecordRequest(
    val type: String,
    val occurredAt: String,
    val note: String?,
)
