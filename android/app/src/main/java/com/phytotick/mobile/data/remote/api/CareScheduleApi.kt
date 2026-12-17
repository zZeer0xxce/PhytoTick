package com.phytotick.mobile.data.remote.api

import com.phytotick.mobile.data.remote.dto.schedule.CareScheduleDto
import com.phytotick.mobile.data.remote.dto.schedule.CareScheduleResponse
import com.phytotick.mobile.data.remote.dto.schedule.SaveCareScheduleRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface CareScheduleApi {
    @GET("api/v1/plants/{plantId}/schedule")
    suspend fun getCareSchedule(
        @Path("plantId") plantId: String,
    ): CareScheduleResponse

    @PUT("api/v1/plants/{plantId}/schedule")
    suspend fun saveCareSchedule(
        @Path("plantId") plantId: String,
        @Body request: SaveCareScheduleRequest,
    ): CareScheduleDto

    @DELETE("api/v1/plants/{plantId}/schedule")
    suspend fun disableCareSchedule(
        @Path("plantId") plantId: String,
    ): CareScheduleDto
}
