package com.phytotick.mobile.data.remote.dto.care

data class CareRecordDto(
    val careRecordId: String,
    val plantId: String,
    val type: String,
    val occurredAt: String,
    val note: String?,
    val createdAt: String,
    val updatedAt: String,
    val version: Int,
)
