package com.phytotick.mobile.domain.hardware

interface CameraGateway {
    suspend fun capturePhoto(): String
}
