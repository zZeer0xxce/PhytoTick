package com.phytotick.mobile.data.remote.api

import com.phytotick.mobile.data.remote.dto.care.CareRecordDto
import com.phytotick.mobile.data.remote.dto.care.CreateCareRecordRequest
import com.phytotick.mobile.data.remote.dto.care.UpdateCareRecordRequest
import com.phytotick.mobile.data.remote.dto.common.ItemsResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface CareRecordApi {
    @GET("api/v1/plants/{plantId}/care-records")
    suspend fun getCareRecords(
        @Path("plantId") plantId: String,
    ): ItemsResponse<CareRecordDto>

    @POST("api/v1/plants/{plantId}/care-records")
    suspend fun addCareRecord(
        @Path("plantId") plantId: String,
        @Body request: CreateCareRecordRequest,
    ): CareRecordDto

    @PATCH("api/v1/care-records/{id}")
    suspend fun updateCareRecord(
        @Path("id") careRecordId: String,
        @Body request: UpdateCareRecordRequest,
    ): CareRecordDto

    @DELETE("api/v1/care-records/{id}")
    suspend fun deleteCareRecord(
        @Path("id") careRecordId: String,
    )
}
