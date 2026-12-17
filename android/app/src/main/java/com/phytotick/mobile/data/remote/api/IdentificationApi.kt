
package com.phytotick.mobile.data.remote.api

import com.phytotick.mobile.data.remote.dto.identification.IdentificationResponse
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface IdentificationApi {
    @Multipart
    @POST("api/v1/identify")
    suspend fun identify(
        @Part photo: MultipartBody.Part,
    ): IdentificationResponse
}
