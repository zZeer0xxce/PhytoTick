package com.phytotick.mobile.data.remote.api

import com.phytotick.mobile.data.remote.dto.user.UpdateDisplayNameRequest
import com.phytotick.mobile.data.remote.dto.user.UserProfileDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH

interface UserApi {
    @GET("api/v1/users/me")
    suspend fun getCurrentUser(): UserProfileDto

    @PATCH("api/v1/users/me")
    suspend fun updateDisplayName(
        @Body request: UpdateDisplayNameRequest,
    ): UserProfileDto
}
