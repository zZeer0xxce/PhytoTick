package com.phytotick.mobile.data.remote.api

import com.phytotick.mobile.data.remote.dto.common.ItemsResponse
import com.phytotick.mobile.data.remote.dto.plant.CreatePlantRequest
import com.phytotick.mobile.data.remote.dto.plant.PlantDto
import com.phytotick.mobile.data.remote.dto.plant.UpdatePlantRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface PlantApi {
    @GET("api/v1/plants")
    suspend fun getPlants(): ItemsResponse<PlantDto>

    @GET("api/v1/plants/{id}")
    suspend fun getPlant(
        @Path("id") plantId: String,
    ): PlantDto

    @POST("api/v1/plants")
    suspend fun addPlant(
        @Body request: CreatePlantRequest,
    ): PlantDto

    @PATCH("api/v1/plants/{id}")
    suspend fun updatePlant(
        @Path("id") plantId: String,
        @Body request: UpdatePlantRequest,
    ): PlantDto

    @DELETE("api/v1/plants/{id}")
    suspend fun deletePlant(
        @Path("id") plantId: String,
    )
}
