package com.phytotick.mobile.data.remote.dto.common

data class ApiErrorResponse(
    val error: ApiErrorDto? = null,
)

data class ApiErrorDto(
    val code: String? = null,
    val message: String? = null,
)
